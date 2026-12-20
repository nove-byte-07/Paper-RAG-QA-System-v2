package com.agentkb.ragstudentqa.service;

import java.io.File;
import com.agentkb.ragstudentqa.entity.PaperChunk;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfUtil {

    // 原来的：读取本地文件路径（保留）
    public List<PaperChunk> readPdf(String filePath) throws Exception {
        File pdfFile = new File(filePath);
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            List<PaperChunk> pageList = new ArrayList<>();
            int pageCount = document.getNumberOfPages();
            for (int i = 1; i <= pageCount; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String pageText = stripper.getText(document).trim();
                if (!pageText.isBlank()) {
                    PaperChunk chunk = new PaperChunk();
                    chunk.setText(pageText);
                    pageList.add(chunk);
                }
            }
            return pageList;
        }
    }

    // 新增重载：适配前端上传的 MultipartFile，我们现在上传接口要用这个！
    public List<PaperChunk> readPdf(MultipartFile file) throws IOException {
        try (InputStream is = file.getInputStream();
             PDDocument document = PDDocument.load(is)) {
            PDFTextStripper stripper = new PDFTextStripper();
            List<PaperChunk> pageList = new ArrayList<>();
            int pageCount = document.getNumberOfPages();
            for (int i = 1; i <= pageCount; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String pageText = stripper.getText(document).trim();
                if (!pageText.isBlank()) {
                    PaperChunk chunk = new PaperChunk();
                    chunk.setText(pageText);
                    pageList.add(chunk);
                }
            }
            return pageList;
        }
    }
}
