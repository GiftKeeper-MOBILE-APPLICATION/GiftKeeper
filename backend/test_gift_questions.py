import io
import json
import unittest
from unittest.mock import patch

from gift_questions import generate_answer


class GiftQuestionTests(unittest.TestCase):
    @patch("gift_questions.urlopen")
    def test_extracts_direct_answer_from_responses_api(self, urlopen):
        question = "有没有什么礼物适合在母亲节送给母亲？"
        reply = {
            "status": "completed",
            "output": [
                {"type": "reasoning", "summary": []},
                {
                    "type": "message",
                    "role": "assistant",
                    "content": [{"type": "output_text", "text": "可以送一本家庭照片书。"}],
                },
            ],
        }
        urlopen.return_value = io.BytesIO(json.dumps(reply).encode())
        self.assertEqual(generate_answer(question, "test-key", "test-model"), "可以送一本家庭照片书。")
        request = urlopen.call_args.args[0]
        self.assertEqual(json.loads(request.data)["input"], question)
        self.assertFalse(json.loads(request.data)["store"])
        self.assertEqual(request.get_header("Authorization"), "Bearer test-key")

    @patch("gift_questions.urlopen")
    def test_incomplete_reply_triggers_the_clients_fallback(self, urlopen):
        urlopen.return_value = io.BytesIO(b'{"status":"incomplete","output":[]}')
        with self.assertRaises(ValueError):
            generate_answer("母亲节送什么", "test-key", "test-model")


if __name__ == "__main__":
    unittest.main()
