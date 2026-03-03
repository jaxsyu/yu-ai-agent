package com.yjx.yuaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool tool = new FileOperationTool();
        String filename = "黑色毛衣.txt";
        String result = tool.readFile(filename);
        assertNotNull(result);
    }

    @Test
    void writeFile() {
        FileOperationTool tool = new FileOperationTool();
        String filename = "黑色毛衣.txt";
        String content = "一件黑色毛衣";
        String result = tool.writeFile(filename, content);
        assertNotNull(result);
    }
}
