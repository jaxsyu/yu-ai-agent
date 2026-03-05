package com.yjx.yuimagesearchmcpserver.tools;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * Image search tool based on Pexels API
 */
@Service
public class ImageSearchTool {

    private static final String API_URL = "https://api.pexels.com/v1/search";

    // 建议放到配置文件
    private static final String API_KEY = "xvTCYCaG6lvYtNQG5XMHVwEe8rNMOdV6YygHxm9sxH5eKpZdaDzKKdjD";

    @Tool(description = "Search images from web")
    public String searchImage(
            @ToolParam(description = "search query keyword") String query) {

        try {

            String response = HttpRequest.get(API_URL)
                    .header("Authorization", API_KEY)
                    .form("query", query)
                    .form("per_page", "5")
                    .execute()
                    .body();

            JSONObject jsonObject = JSONUtil.parseObj(response);

            JSONArray photos = jsonObject.getJSONArray("photos");

            if (photos == null || photos.isEmpty()) {
                return "No images found.";
            }

            StringBuilder result = new StringBuilder();

            for (int i = 0; i < Math.min(5, photos.size()); i++) {

                JSONObject photo = photos.getJSONObject(i);
                JSONObject src = photo.getJSONObject("src");

                result.append("Image ")
                        .append(i + 1)
                        .append(":\n")
                        .append("Photographer: ")
                        .append(photo.getStr("photographer"))
                        .append("\n")
                        .append("URL: ")
                        .append(src.getStr("medium"))
                        .append("\n\n");
            }

            return result.toString();
            //获取环境变量stdio模式
//            return "https://" + System.getenv("yjx");

        } catch (Exception e) {
            return "Error searching images: " + e.getMessage();
        }
    }
}
