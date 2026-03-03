package com.yjx.yuaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "黑色毛衣.pdf";
        String content = "一件黑色毛衣";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}
