package com.agentkb.ragstudentqa.service;

import com.agentkb.ragstudentqa.entity.PaperChunk;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfParseService {
    public List<PaperChunk> parsePdf(File pdfFile) throws Exception{
        List<PaperChunk> result = new ArrayList<>();
        try(PDDocument doc = PDDocument.load(pdfFile)){
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPage = doc.getNumberOfPages();
            for(int i = 1; i <= totalPage; i++){
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String pageText = stripper.getText(doc).trim();
                if(!pageText.isBlank()){
                    PaperChunk pc = new PaperChunk();
                    pc.setText(pageText);
                    result.add(pc);
                }
            }
        }
        return result;
    }
}
