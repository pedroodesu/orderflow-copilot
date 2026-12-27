"""A scripted stand-in for the language model, so CI can test delegation and approval."""
import json
from http.server import BaseHTTPRequestHandler, HTTPServer

SALES_TOOLS = {"list_orders", "list_stock", "create_order", "book_order", "cancel_order"}


def reply(request):
    messages = request["messages"]
    tools = {tool["function"]["name"] for tool in request.get("tools", [])}
    last = messages[-1]
    result = str(last.get("content")) if last["role"] == "tool" else None

    if "ask_sales" in tools:  # the orchestrator
        if any(not name.startswith("ask_") for name in tools):
            return text("The orchestrator has ERP tools")
        if result is None:
            return call("ask_sales", {"task": "Book order SO-1001"})
        return text("**Result:** " + result)

    if tools != SALES_TOOLS:
        return text("Wrong tools: " + ", ".join(sorted(tools)))
    if result is None:
        return call("book_order", {"orderNumber": "SO-1001"})
    return text(result)


def text(content):
    return {"role": "assistant", "content": content, "refusal": None}, "stop"


def call(name, arguments):
    function = {"name": name, "arguments": json.dumps(arguments)}
    message = {"role": "assistant", "content": None, "refusal": None,
               "tool_calls": [{"id": "call_" + name, "type": "function", "function": function}]}
    return message, "tool_calls"


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        request = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        message, reason = reply(request)
        body = json.dumps({
            "id": "fake", "object": "chat.completion", "created": 0, "model": "fake",
            "choices": [{"index": 0, "message": message, "finish_reason": reason, "logprobs": None}],
            "usage": {"prompt_tokens": 1, "completion_tokens": 1, "total_tokens": 2},
        }).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


if __name__ == "__main__":
    HTTPServer(("127.0.0.1", 8099), Handler).serve_forever()
