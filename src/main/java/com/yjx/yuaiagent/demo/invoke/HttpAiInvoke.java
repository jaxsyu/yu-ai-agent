//package com.yjx.yuaiagent.demo.invoke;
//
//import cn.hutool.http.HttpRequest;
//import cn.hutool.http.HttpResponse;
//import cn.hutool.http.ContentType;
//import cn.hutool.json.JSONObject;
//public class HttpAiInvoke {
//        public static void main(String[] args) {
//            String apiKey = TestApiKey.API_KEY; // 或直接写字符串
//            String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
//
//            JSONObject body = new JSONObject();
//            body.put("model", "qwen-plus");
//
//            JSONObject systemMsg = new JSONObject()
//                    .set("role", "system")
//                    .set("content", "You are a helpful assistant.");
//            JSONObject userMsg = new JSONObject()
//                    .set("role", "user")
//                    .set("content", "你是谁？");
//
//            JSONObject input = new JSONObject();
//            input.set("messages", new JSONObject[] { systemMsg, userMsg });
//            body.put("input", input);
//
//            JSONObject params = new JSONObject();
//            params.set("result_format", "message");
//            body.put("parameters", params);
//
//            HttpResponse response = HttpRequest.post(url)
//                    .header("Authorization", "Bearer " + apiKey)
//                    .header("Content-Type", ContentType.JSON.toString())
//                    .body(body.toString())
//                    .execute();
//
//            System.out.println("Status: " + response.getStatus());
//            System.out.println("Body: " + response.body());
//        }
//    }
