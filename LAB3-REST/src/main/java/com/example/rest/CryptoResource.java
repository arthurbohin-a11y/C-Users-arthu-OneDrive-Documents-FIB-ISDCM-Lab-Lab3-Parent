package com.example.rest;

import com.example.rest.security.CryptoUtils;
import com.example.rest.security.XmlCryptoUtils;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.crypto.SecretKey;
import java.io.File;
import java.io.StringWriter;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.nio.file.Files;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.core.Context;

@Path("/crypto")
public class CryptoResource {

    @Context
    private ServletContext servletContext;

    private static final String SECRET_KEY_STRING = "isdcm_secret_2026"; // 16 chars for AES-128
    private final SecretKey secretKey = CryptoUtils.getSecretKey(SECRET_KEY_STRING);

    @GET
    @Path("/ping")
    @Produces(MediaType.TEXT_PLAIN)
    public String ping() {
        return "CryptoResource is reachable";
    }

    @GET
    @Path("/encrypt-xml")
    @Produces({MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN})
    public Response encryptXml() {
        try {
            String xmlPath = "/didlFilm1.xml"; 
            String realPath = servletContext.getRealPath(xmlPath);
            
            if (realPath == null) {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .type(MediaType.TEXT_PLAIN)
                        .entity("Could not get real path for " + xmlPath)
                        .build();
            }

            File file = new File(realPath);
            
            if (!file.exists()) {
                 return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .type(MediaType.TEXT_PLAIN)
                        .entity("File not found at: " + realPath)
                        .build();
            }
            
            Document doc = XmlCryptoUtils.loadDocument(file);
            
            // We'll encrypt the <metadata> element
            NodeList metadataNodes = doc.getElementsByTagName("metadata");
            if (metadataNodes.getLength() > 0) {
                Element metadataElement = (Element) metadataNodes.item(0);
                XmlCryptoUtils.encryptElement(doc, metadataElement, secretKey);
                
                StringWriter writer = new StringWriter();
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.transform(new DOMSource(doc), new StreamResult(writer));
                
                return Response.ok(writer.toString()).build();
            }
            return Response.status(Response.Status.NOT_FOUND).entity("Element <metadata> not found").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/decrypt-xml")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_XML)
    public Response decryptXml(String encryptedXml) {
        try {
            File tempFile = File.createTempFile("encrypted", ".xml");
            Files.writeString(tempFile.toPath(), encryptedXml);
            
            Document doc = XmlCryptoUtils.loadDocument(tempFile);
            XmlCryptoUtils.decryptElement(doc, secretKey);
            
            StringWriter writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            
            tempFile.delete();
            return Response.ok(writer.toString()).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/encrypt-video")
    @Produces(MediaType.TEXT_PLAIN)
    public Response testVideoEncryption() {
        try {
            // This is just a test implementation for the PRD requirement
            File inputFile = File.createTempFile("test_video", ".mp4");
            Files.writeString(inputFile.toPath(), "This is dummy video content.");
            
            File outputFile = new File(inputFile.getAbsolutePath() + ".enc");
            
            CryptoUtils.encrypt(secretKey, inputFile, outputFile);
            
            String result = "File encrypted successfully at: " + outputFile.getAbsolutePath();
            return Response.ok(result).build();
        } catch (Exception e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }
}
