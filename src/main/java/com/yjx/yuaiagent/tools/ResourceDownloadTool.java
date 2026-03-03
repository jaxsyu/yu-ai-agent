package com.yjx.yuaiagent.tools;


import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.yjx.yuaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;

/**
 * 资源下载工具
 */
public class ResourceDownloadTool {
    @Tool(description = "Download a resource from a given URL")
    public String downloadResource(@ToolParam(description = "URL of the resource to download") String url,
                                   @ToolParam(description = "Name of the file to save the downloaded resource") String fileName){
        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
        String filepath = fileDir + "/" + fileName;
        try {
            //创建目录
            FileUtil.mkdir(fileDir);
            //使用Hutool的downloadFile方法下载文件
            HttpUtil.downloadFile(url, new File(filepath));
            return "Resource downloaded successfully and saved to: " + filepath;
        } catch (Exception e) {
            return "Failed to download resource: " + e.getMessage();
        }
    }
}
