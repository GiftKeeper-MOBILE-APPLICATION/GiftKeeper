"""Loopback HTTP adapter for GiftKeeper's OpenAI-powered gift questions."""

import argparse
from http.server import BaseHTTPRequestHandler, HTTPServer
import json
import os
from urllib.request import Request, urlopen

RESPONSES_URL = "https://api.openai.com/v1/responses"
MAX_BODY_BYTES = 4096
MAX_QUESTION_LENGTH = 300
INSTRUCTIONS = (
    "你是 GiftKeeper 的送礼问答助手。用自然、准确的中文直接回答送礼问题，"
    "根据收礼人、场合、兴趣、预算提供两到四个有区别的选项，并简述理由。"
    "问题信息足够时直接给出建议。必要时在结尾提出一个简短的补充问题。"
    "使用纯文本和分段，避免生造词和营销话术。"
    "价格只能作为预算分配建议，勿声称掌握实时商品价格、库存或链接。"
    "遇到与送礼无关的问题，简短说明可以协助的送礼主题。"
)


def generate_answer(question, api_key, model):
    payload = {
        "model": model,
        "instructions": INSTRUCTIONS,
        "input": question,
        "max_output_tokens": 900,
        "store": False,
    }
    request = Request(
        RESPONSES_URL,
        data=json.dumps(payload, ensure_ascii=False).encode("utf-8"),
        headers={"Authorization": f"Bearer {api_key}", "Content-Type": "application/json"},
        method="POST",
    )
    with urlopen(request, timeout=16) as response:
        result = json.load(response)
    if not isinstance(result, dict) or result.get("status") != "completed":
        raise ValueError("Incomplete model response")
    parts = [
        part["text"].strip()
        for item in result.get("output", [])
        if item.get("type") == "message" and item.get("role") == "assistant"
        for part in item.get("content", [])
        if part.get("type") == "output_text" and isinstance(part.get("text"), str)
    ]
    answer = "\n\n".join(part for part in parts if part)
    if not answer:
        raise ValueError("Empty model response")
    return answer


def handler_for(api_key, model):
    class GiftQuestionHandler(BaseHTTPRequestHandler):
        timeout = 5

        def do_POST(self):
            if self.path != "/ask":
                self.reply(404, {"error": "not_found"})
                return
            try:
                length = int(self.headers.get("Content-Length", "0"))
                if not 0 < length <= MAX_BODY_BYTES:
                    self.reply(413, {"error": "invalid_body_size"})
                    return
                payload = json.loads(self.rfile.read(length))
                question = payload.get("question") if isinstance(payload, dict) else None
                if not isinstance(question, str) or not 0 < len(question.strip()) <= MAX_QUESTION_LENGTH:
                    self.reply(400, {"error": "invalid_question"})
                    return
            except (ValueError, TimeoutError):
                self.reply(400, {"error": "invalid_request"})
                return

            try:
                answer = generate_answer(question.strip(), api_key, model)
            except (OSError, ValueError):
                self.reply(502, {"error": "model_unavailable"})
                return
            self.reply(200, {"answer": answer})

        def reply(self, status, payload):
            body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
            try:
                self.send_response(status)
                self.send_header("Content-Type", "application/json; charset=utf-8")
                self.send_header("Content-Length", str(len(body)))
                self.send_header("Cache-Control", "no-store")
                self.end_headers()
                self.wfile.write(body)
            except (BrokenPipeError, ConnectionResetError, TimeoutError):
                pass

        def log_message(self, format, *args):
            pass

    return GiftQuestionHandler


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()
    api_key = os.environ.get("OPENAI_API_KEY", "").strip()
    if not api_key:
        parser.exit(2, "Set OPENAI_API_KEY on the backend before starting.\n")
    model = os.environ.get("OPENAI_MODEL", "gpt-5-mini").strip() or "gpt-5-mini"
    with HTTPServer(("127.0.0.1", args.port), handler_for(api_key, model)) as server:
        print(f"GiftKeeper questions listening on http://127.0.0.1:{server.server_port}/ask", flush=True)
        server.serve_forever()


if __name__ == "__main__":
    main()
