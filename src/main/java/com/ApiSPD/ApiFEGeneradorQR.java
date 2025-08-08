package com.ApiSPD;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Hashtable;
import java.util.List;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import com.ApiSPD.Projection.TblDctosDTO;
import com.ApiSPD.Service.dbaquamovil.TblDctosService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;


@Component
public class ApiFEGeneradorQR implements Runnable {
	
	//
    Thread hilo;

    //
    private int idLocal;
    private int idTipoOrden;
    private int indicador;
    private int idDcto;
    private String qr;
    private String pathQr;
    private String pathZip;
    private String charSeparator;
    private String zip;
    
    @Autowired
    TblDctosService tblDctosService;
    
    @Override
    public void run() {

        System.out.println("ApiFEGeneradorQR iniciando.");

        try {
        	
        	List<TblDctosDTO> unDcto = tblDctosService.listaUnDcto(getIdLocal(), getIdTipoOrden(), getIndicador(), getIdDcto());

            //
            String qrCodeText = "";
            String zipText = getZip();
            
            for(TblDctosDTO dcto : unDcto) {           	
            	qrCodeText = dcto.getQr();
            	
            }
            

            System.out.println("qrCodeText " + qrCodeText);
            //System.out.println("zipText " + zipText);

            //
            //String filePath = "C:\\proyectoWeb\\FileGral\\" + xSistema + "\\qr\\" + getIdLocal() + "\\" + getIdDcto() + ".png";
            String filePath = getPathQr() + getIdLocal() + getCharSeparator() + (int) getIdDcto() + ".png";
            //String directoryPath = "C:\\proyectoWeb\\FileGral\\" + xSistema + "\\qr\\" + getIdLocal();
            String directoryPath = getPathQr() + getIdLocal();
            //String filePathZip = "C:\\proyectoWeb\\FileGral\\" + xSistema + "\\zip\\" + getIdLocal() + "\\" + getIdDcto() + ".zip";
            String filePathZip = getPathZip() + getIdLocal() + getCharSeparator() + (int) getIdDcto() + ".xml";
            //String directoryPathZip = "C:\\proyectoWeb\\FileGral\\" + xSistema + "\\zip\\" + getIdLocal();
            String directoryPathZip = getPathZip() + getIdLocal();
            //
            int size = 400;

            //
            String fileType = "png";

            File qrFile = new File(filePath);
            File qrDirectory = new File(directoryPath);
            if (!qrDirectory.isDirectory()) {
                qrDirectory.mkdirs();
            }
            createQRImage(qrFile, qrCodeText, size, fileType);
            System.out.println("DONE");
            
            
          //---------- GUARDA EL BASE64 EN XML SIN ALTERARLO ------------------

			String base64 = getZip(); 

			// Decodificar
			byte[] decodedBytes = Base64.getDecoder().decode(base64);

			// Asegura que el directorio exista
			File zipDirectory = new File(directoryPathZip);
			if (!zipDirectory.isDirectory()) {
			    zipDirectory.mkdirs();
			}

			// Guardar directamente como archivo 
			Path outputPath = Paths.get(filePathZip);
			Files.write(outputPath, decodedBytes);

			System.out.println("XML guardado sin alterar la firma: " + filePathZip);

			// Establecer el pathZip para el objeto
			setPathZip(filePathZip);

        } catch (WriterException ex) {
        } catch (IOException ex) {
        } catch (Exception ex) {
        } finally {

            //
            System.out.println("ApiFEGeneradorQR terminado.");

        }

    }

    //
    private static void createQRImage(File qrFile, String qrCodeText, int size,
            String fileType) throws WriterException, IOException {

        // Create the ByteMatrix for the QR-Code that encodes the given String
        Hashtable hintMap = new Hashtable();

        hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        BitMatrix byteMatrix = qrCodeWriter.encode(qrCodeText,
                BarcodeFormat.QR_CODE, size, size, hintMap);

        // Make the BufferedImage that are to hold the QRCode
        int matrixWidth = byteMatrix.getWidth();

        BufferedImage image = new BufferedImage(matrixWidth, matrixWidth,
                BufferedImage.TYPE_INT_RGB);

        image.createGraphics();

        Graphics2D graphics = (Graphics2D) image.getGraphics();

        graphics.setColor(Color.WHITE);

        graphics.fillRect(0, 0, matrixWidth, matrixWidth);

        // Paint and save the image using the ByteMatrix
        graphics.setColor(Color.BLACK);

        for (int i = 0; i < matrixWidth; i++) {

            for (int j = 0; j < matrixWidth; j++) {

                if (byteMatrix.get(i, j)) {

                    graphics.fillRect(i, j, 1, 1);

                }
            }
        }

        ImageIO.write(image, fileType, qrFile);

    }

    public int getIdLocal() {
        return idLocal;
    }

    public void setIdLocal(int idLocal) {
        this.idLocal = idLocal;
    }

    public int getIdDcto() {
        return idDcto;
    }

    public void setIdDcto(int idDcto) {
        this.idDcto = idDcto;
    }

    public String getQr() {
        return qr;
    }

    public void setQr(String qr) {
        this.qr = qr;
    }

    public int getIdTipoOrden() {
        return idTipoOrden;
    }

    public void setIdTipoOrden(int idTipoOrden) {
        this.idTipoOrden = idTipoOrden;
    }

    public int getIndicador() {
        return indicador;
    }

    public void setIndicador(int indicador) {
        this.indicador = indicador;
    }

    public void setPathZip(String pathZip) {
        this.pathZip = pathZip;
    }

    public String getPathQr() {
        return pathQr;
    }

    public void setPathQr(String pathQr) {
        this.pathQr = pathQr;
    }

    public String getPathZip() {
        return pathZip;
    }

    public String getCharSeparator() {
        return charSeparator;
    }

    public void setCharSeparator(String charSeparator) {
        this.charSeparator = charSeparator;
    }

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

}
