import os
from openai import OpenAI
import json
import requests
class ChatAPI:
    def __init__(self, deepseek_api_key,qwen_api_key):
        self.deepseek_client = OpenAI(
            api_key=deepseek_api_key,
            base_url="https://api.deepseek.com"
        )
        self.qwen_headers = {
            "Authorization": f"Bearer {qwen_api_key}",
            "Content-Type": "application/json"
        }
        self.qwen_url = "https://api.siliconflow.cn/v1/chat/completions"
    def deepseek_request(self, messages, model="deepseek-chat", stream=False):
        """DeepSeek API请求方法"""
        response = self.deepseek_client.chat.completions.create(
            model=model,
            messages=messages,
            stream=stream
        )
        return response.choices[0].message.content
    def qwen_request(self, messages, model="Qwen/Qwen2.5-14B-Instruct",
                     max_tokens=512, temperature=0.7):
        """Qwen API请求方法"""
        payload = {
            "model": model,
            "messages": messages,
            "stream": False,
            "max_tokens": max_tokens,
            "temperature": temperature,
            "top_p": 0.7,
            "top_k": 50,
            "frequency_penalty": 0.5,
            "response_format": {"type": "text"}
        }

        try:
            response = requests.post(
                self.qwen_url,
                json=payload,
                headers=self.qwen_headers
            )
            response.raise_for_status()
            data = response.json()
            return data['choices'][0]['message']['content']
        except requests.exceptions.RequestException as e:
            return f"Request Error: {str(e)}"
        except KeyError:
            return "Error parsing API response"

# 使用示例
if __name__ == "__main__":
    # 初始化实例（从环境变量读取 API Key）
    chat = ChatAPI(
        deepseek_api_key=os.environ.get('DEEPSEEK_API_KEY', 'your-deepseek-key'),
        qwen_api_key=os.environ.get('QWEN_API_KEY', 'your-qwen-key')
    )

    # 构造通用消息
    messages = [
        {"role": "user", "content": "你是专业心理咨询师，面向在校大学生。情绪分为愤怒、困惑、快乐、中性、悲伤五类。请根据检测结果，从情绪判断、心理状态评估、调节建议、长期影响、专业干预五个方面，简洁专业且有同理心地分点分析："}
    ]

    # 调用DeepSeek
    # print("DeepSeek Response:")
    # print(chat.deepseek_request([{"role": "system", "content": "You are a helpful assistant"}] + messages))

    #调用Qwen
    print("\nQwen Response:")
    print(chat.qwen_request(messages))