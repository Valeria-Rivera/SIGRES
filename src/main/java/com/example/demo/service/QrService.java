
package com.example.demo.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@Service
public class QrService {

    public String generarQR(Long idPrestamo) {

        try {
            String contenido = "SIGRES-" + idPrestamo;

            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            BitMatrix matriz = qrCodeWriter.encode(
                    contenido,
                    BarcodeFormat.QR_CODE,
                    250,
                    250
            );

            ByteArrayOutputStream salida = new ByteArrayOutputStream();

            MatrixToImageWriter.writeToStream(
                    matriz,
                    "PNG",
                    salida
            );

            return Base64.getEncoder().encodeToString(salida.toByteArray());

        } catch (WriterException | IOException e) {
            throw new RuntimeException("Error al generar el código QR", e);
        }
    }
}
