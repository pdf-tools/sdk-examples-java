/****************************************************************************
 *
 * File:            pdftoolsbarcodes.java
 *
 * Usage:           java pdftoolsbarcodes <inputPath> <outputPath> <barcodesPath>
 *                  
 * Title:           Extract barcodes from a PDF
 *                  
 * Description:     Detect barcodes in a PDF document and write them as XML.
 *                  The processed PDF is written to the output path; the
 *                  recognized barcodes (value, type, page, and bounding box)
 *                  are written to a separate XML file.
 *                  
 * Author:          PDF Tools AG
 *
 * Copyright:       Copyright (C) 2026 PDF Tools AG, Switzerland
 *                  Permission to use, copy, modify, and distribute this
 *                  software and its documentation for any purpose and without
 *                  fee is hereby granted, provided that the above copyright
 *                  notice appear in all copies and that both that copyright
 *                  notice and this permission notice appear in supporting
 *                  documentation. This software is provided "as is" without
 *                  express or implied warranty.
 *
 ***************************************************************************/

package PdfToolsBarcodes;

import java.util.stream.Collectors;

import java.io.File;
import com.pdftools.sys.FileStream;
import com.pdftools.Sdk;
import com.pdftools.pdf.Document;
import com.pdftools.ocr.Engine;
import com.pdftools.ocr.Processor;
import com.pdftools.ocr.OcrOptions;
import com.pdftools.ocr.BarcodeHandling;
import com.pdftools.ocr.PageProcessingMode;

public class PdfToolsBarcodes
{
    static void usage() {
        System.out.println("Usage: java pdftoolsbarcodes <inputPath> <outputPath> <barcodesPath>");
    }

    public static void main(String[] args)
    {
        // Check command line parameters
        if (args.length < 3 || args.length > 3) {
            usage();
            return;
        }

        try
        {
            // By default, a test license key is active. In this case, a watermark is added to the output. 
            // If you have a license key, please uncomment the following call and set the license key.
            // Sdk.initialize("<-- insert license key -->");

            barcodes(args[0], args[1], args[2]);

            System.out.println("Execution successful.");
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void barcodes(String inPath, String outPath, String barcodesPath) throws Exception
    {
        // Create the barcode reader OCR engine
        try (Engine engine = Engine.create("barcodes")) {

            // Open input document
            try (
                FileStream inStr = new FileStream(inPath, FileStream.Mode.READ_ONLY);
                Document inDoc = Document.open(inStr)) {

                // Configure OCR options for barcode extraction
                OcrOptions options = new OcrOptions();

                // Configure barcode handling: extract detected barcodes as XML
                try (FileStream barcodesStr = new FileStream(barcodesPath, FileStream.Mode.READ_WRITE_NEW)) {
                    options.getBarcodeOptions().setMode(BarcodeHandling.EXTRACT);
                    options.getBarcodeOptions().setXmlOutputStream(barcodesStr);

                    // Configure page OCR: process all non-empty pages so the barcode engine runs on each
                    options.getPageOptions().setMode(PageProcessingMode.ALL);

                    // Create the OCR processor and add a warning handler
                    Processor processor = new Processor();
                    processor.addWarningListener(new Processor.WarningListener() {
                        @Override
                        public void warning(Processor.Warning event) {
                            System.out.println(String.format("- %s: %s (%s%s)",
                                event.getCategory(), event.getMessage(), event.getContext(),
                                event.getPageNo() > 0 ? " page " + event.getPageNo() : ""));
                        }
                    });

                    // Create stream for output PDF
                    try (FileStream outStr = new FileStream(outPath, FileStream.Mode.READ_WRITE_NEW)) {

                        // Process the document: detect barcodes and write them to barcodesPath as XML
                        try (Document outDoc = processor.process(inDoc, engine, outStr, options, null)) {
                        }
                    }
                }
            }
        }
    }
}
