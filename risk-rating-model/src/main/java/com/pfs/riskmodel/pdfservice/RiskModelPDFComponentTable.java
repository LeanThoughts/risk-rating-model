package com.pfs.riskmodel.pdfservice;

import java.io.InputStream;

import org.springframework.core.io.ClassPathResource;

import com.google.common.io.ByteStreams;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.pfs.riskmodel.domain.RiskComponent;
import com.pfs.riskmodel.domain.RiskFactor;
import com.pfs.riskmodel.domain.RiskModelTemplate;
import com.pfs.riskmodel.domain.RiskSubFactor;
import com.pfs.riskmodel.domain.RiskSubFactorAttribute;

/**
 * Created by sajeev on 03-Jan-19.
 */
public class RiskModelPDFComponentTable {

        private static Image getImage() throws Exception {
            ClassPathResource logo = new ClassPathResource("images/Tick_Icon.png");
            try (InputStream inputStream = logo.getInputStream()) {
                Image image = Image.getInstance(ByteStreams.toByteArray(inputStream));
                image.scalePercent(50f);
                image.setAlignment(Element.ALIGN_CENTER);
                return image;
            }
        }



    public Document buildRiskComponentTable(Document doc,
                                            RiskModelTemplate riskModelTemplate,
                                            RiskComponent riskComponent) throws Exception {

        // Main Header Font - Risk Component
        Font mainHeaderFont = new Font(Font.FontFamily.HELVETICA);
        mainHeaderFont.setColor(BaseColor.WHITE);
        mainHeaderFont.setSize(12);

        // Sub Header Font - Risk Factor
        Font subHeaderFont = new Font(Font.FontFamily.HELVETICA);
        subHeaderFont.setColor(BaseColor.WHITE);
        subHeaderFont.setSize(10);

        // Header Font - Risk Sub Factor
        Font headerfont = new Font(Font.FontFamily.HELVETICA);
        headerfont.setColor(BaseColor.WHITE);
        headerfont.setSize(8);

        // Value Font
        Font valueFont = new Font(Font.FontFamily.HELVETICA);
        valueFont.setColor(BaseColor.BLACK);
        valueFont.setSize(8);

        // Value Font
        Font selectedValueFont = new Font(Font.FontFamily.HELVETICA);
        selectedValueFont.setColor(BaseColor.BLACK);
        selectedValueFont.setStyle(Font.BOLD);
        selectedValueFont.setSize(9);

        //Project Details Table
        float[] columnWidths = {10, 2, 2};
        PdfPTable projectDetailsTable = new PdfPTable(columnWidths);
        projectDetailsTable.setWidthPercentage(100.0f);

        projectDetailsTable.setSpacingBefore(20);


        // First Row - Risk Component Description
        // First Column - Risk Component Description
        PdfPCell projectDetailsCell1 = new PdfPCell();
        projectDetailsCell1.setBackgroundColor(BaseColor.BLUE.darker().darker().darker().darker());
        projectDetailsCell1.setPhrase(new Phrase(riskComponent.getDescription(), mainHeaderFont));
        projectDetailsCell1.setColspan(3);
        projectDetailsCell1.setHorizontalAlignment(Element.ALIGN_CENTER);

        projectDetailsCell1.setFixedHeight(20);
        projectDetailsTable.addCell(projectDetailsCell1);
        projectDetailsTable.completeRow();


        for (RiskFactor riskFactor : riskComponent.getRiskFactors()) {

            Integer riskFactorSectionNumber = riskFactor.getItemNo();
            if (riskComponent.getRiskFactors().size() >= 1) {
                // First Row - Risk Factor  Description
                // First Column - Risk Type Description
                projectDetailsCell1 = new PdfPCell();
                projectDetailsCell1.setBackgroundColor(BaseColor.GRAY);
                projectDetailsCell1.setFixedHeight(15);

                String sectionNumber = riskComponent.getItemNo().toString() + "." +
                        riskFactor.getItemNo().toString();

                projectDetailsCell1.setPhrase(new Phrase(sectionNumber + "  " + riskFactor.getDescription(), subHeaderFont));
                projectDetailsCell1.setColspan(3);
                projectDetailsCell1.setHorizontalAlignment(Element.ALIGN_LEFT);
                projectDetailsTable.addCell(projectDetailsCell1);
                projectDetailsTable.completeRow();
            }

            for (RiskSubFactor riskSubFactor : riskFactor.getRiskSubFactors()) {

                Integer riskSubFactorSectionNumber = riskSubFactor.getItemNo();
                // First Row - Risk Factor  Description
                // First Column - Risk Type Description
                projectDetailsCell1 = new PdfPCell();
                projectDetailsCell1.setBackgroundColor(BaseColor.LIGHT_GRAY.darker().darker().darker());

                String sectionNumber = " ";

                if (riskComponent.getRiskFactors().size() >= 1) {
                    sectionNumber = riskComponent.getItemNo().toString() + "." +
                            riskFactor.getItemNo().toString() + "." +
                            riskSubFactor.getItemNo().toString();

                } else {
                    sectionNumber = riskComponent.getItemNo().toString() + "." +
                            riskSubFactor.getItemNo().toString();
                }
                projectDetailsCell1.setPhrase(new Phrase(sectionNumber + "  " + riskSubFactor.getDescription(), headerfont));
                projectDetailsCell1.setColspan(3);
                projectDetailsCell1.setHorizontalAlignment(Element.ALIGN_LEFT);
                projectDetailsTable.addCell(projectDetailsCell1);
                projectDetailsTable.completeRow();

                for (RiskSubFactorAttribute riskSubFactorAttribute : riskSubFactor.getRiskSubFactorAttributes()) {
                    // Second Row - Risk Component  Column Headings
                    // First Column - Risk Component Label
                    projectDetailsCell1 = new PdfPCell();
                    projectDetailsCell1.setBackgroundColor(BaseColor.WHITE);
                    projectDetailsCell1.setPhrase(new Phrase(riskSubFactorAttribute.getDescription(), valueFont));

                    // Second Column - Score Label
                    PdfPCell projectDetailsCell2 = new PdfPCell();
                    projectDetailsCell2.setBackgroundColor(BaseColor.WHITE);
                    projectDetailsCell2.setHorizontalAlignment(Element.ALIGN_CENTER);


                    //Score against each parameter (ranging between 0 to 10) should not be visible to the users of the Dept 1 and Dept 3.
                    if (riskModelTemplate.getPurpose().getCode().equals("02")) {
                        if (riskSubFactorAttribute.getIsSelected())
                            projectDetailsCell2.setPhrase(new Phrase(riskSubFactorAttribute.getScore().toString(), selectedValueFont));
                        else
                            projectDetailsCell2.setPhrase(new Phrase(riskSubFactorAttribute.getScore().toString(), valueFont));
                    }
                    else {
                        projectDetailsCell2.setPhrase(new Phrase(" ", valueFont));
                        projectDetailsCell2.setBackgroundColor(BaseColor.GRAY.brighter());

                    }

                    // Third Column - Score Label
                    PdfPCell projectDetailsCell3 = new PdfPCell();
                    projectDetailsCell3.setBackgroundColor(BaseColor.WHITE);
                    projectDetailsCell3.setHorizontalAlignment(Element.ALIGN_CENTER);
                    projectDetailsCell3.setVerticalAlignment(Element.ALIGN_CENTER);

                    if (riskSubFactorAttribute.getIsSelected() == true) {
                        projectDetailsCell1.setBackgroundColor(BaseColor.YELLOW.brighter().brighter());
                        projectDetailsCell2.setBackgroundColor(BaseColor.YELLOW.brighter().brighter());
                        projectDetailsCell3.setBackgroundColor(BaseColor.YELLOW.brighter().brighter());
                        projectDetailsCell3.addElement(this.getImage());
                    } else
                        projectDetailsCell3.setPhrase(new Phrase(" ", valueFont));

                    projectDetailsTable.addCell(projectDetailsCell1);
                    projectDetailsTable.addCell(projectDetailsCell2);
                    projectDetailsTable.addCell(projectDetailsCell3);
                    projectDetailsTable.completeRow();
                }
            }
        }
        doc.add(projectDetailsTable);


        return doc;
    }
}
