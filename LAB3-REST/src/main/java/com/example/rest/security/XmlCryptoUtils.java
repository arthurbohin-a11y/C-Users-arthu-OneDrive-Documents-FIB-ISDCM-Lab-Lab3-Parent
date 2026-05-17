package com.example.rest.security;

import org.apache.xml.security.encryption.XMLCipher;
import org.apache.xml.security.utils.EncryptionConstants;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

public class XmlCryptoUtils {

    static {
        org.apache.xml.security.Init.init();
    }

    /**
     * Encrypts an XML element using AES-128.
     * @param doc The XML document.
     * @param elementToEncrypt The element to encrypt.
     * @param key The secret key.
     * @return The encrypted document.
     * @throws Exception
     */
    public static Document encryptElement(Document doc, Element elementToEncrypt, SecretKey key) throws Exception {
        XMLCipher xmlCipher = XMLCipher.getInstance(XMLCipher.AES_128);
        xmlCipher.init(XMLCipher.ENCRYPT_MODE, key);
        
        // Use false to encrypt the whole element, true for only contents
        xmlCipher.doFinal(doc, elementToEncrypt, false);
        
        return doc;
    }

    /**
     * Decrypts an XML document.
     * @param doc The encrypted XML document.
     * @param key The secret key.
     * @return The decrypted document.
     * @throws Exception
     */
    public static Document decryptElement(Document doc, SecretKey key) throws Exception {
        // Find the EncryptedData element
        NodeList nodeList = doc.getElementsByTagNameNS(EncryptionConstants.EncryptionSpecNS, EncryptionConstants._TAG_ENCRYPTEDDATA);
        if (nodeList.getLength() == 0) {
            throw new Exception("No EncryptedData element found");
        }
        Element encryptedDataElement = (Element) nodeList.item(0);

        XMLCipher xmlCipher = XMLCipher.getInstance(XMLCipher.AES_128);
        xmlCipher.init(XMLCipher.DECRYPT_MODE, key);
        
        xmlCipher.doFinal(doc, encryptedDataElement);
        
        return doc;
    }

    // Helper methods for file I/O
    public static Document loadDocument(File file) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(file);
    }

    public static void saveDocument(Document doc, File file) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        transformer.transform(source, result);
    }
}
