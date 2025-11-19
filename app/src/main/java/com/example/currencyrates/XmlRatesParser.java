package com.example.currencyrates;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * Parser class responsible for reading XML from FloatRates
 * and converting it to a list of CurrencyRate objects.
 */
public class XmlRatesParser {

    private static final String TAG_ITEM = "item";
    private static final String TAG_TARGET_CURRENCY = "targetCurrency";
    private static final String TAG_EXCHANGE_RATE = "exchangeRate";

    public List<CurrencyRate> parse(InputStream inputStream)
            throws ParserConfigurationException, IOException, SAXException {

        List<CurrencyRate> result = new ArrayList<>();

        if (inputStream == null) {
            return result;
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document = builder.parse(inputStream);
        document.getDocumentElement().normalize();

        NodeList rateNodes = document.getElementsByTagName(TAG_ITEM);

        for (int i = 0; i < rateNodes.getLength(); i++) {
            Element itemElement = (Element) rateNodes.item(i);

            String currencyCode = getChildText(itemElement, TAG_TARGET_CURRENCY);
            String rateText = getChildText(itemElement, TAG_EXCHANGE_RATE);

            if (currencyCode == null || rateText == null) {
                continue;
            }

            try {
                double rate = Double.parseDouble(rateText);
                result.add(new CurrencyRate(currencyCode.toUpperCase(), rate));
            } catch (NumberFormatException ex) {
                // Ignore invalid rate values
            }
        }

        return result;
    }

    private String getChildText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes == null || nodes.getLength() == 0) {
            return null;
        }
        if (nodes.item(0).getFirstChild() == null) {
            return null;
        }
        return nodes.item(0).getFirstChild().getNodeValue();
    }
}
