package com.example.service;

import com.example.entity.CurrencyRate;
import com.example.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class CbrCurrencyService {

    private static final String CBR_URL = "https://cbr.ru/scripts/XML_daily.asp";

    @Autowired
    private RestTemplate restTemplate;

    public List<CurrencyRate> getCurrentRates() {
        try {
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String urlString = CBR_URL + "?date_req=" + dateStr;
            String xmlResponse = restTemplate.getForObject(urlString, String.class);
            System.out.println("Запрос к ЦБ: " + urlString);

            if (xmlResponse == null || xmlResponse.trim().isEmpty()) {
                throw new ExternalServiceException("Пустой ответ от ЦБ");
            }

            System.out.println("XML получен (" + xmlResponse.length() + " символов)");

            if (xmlResponse == null || xmlResponse.isEmpty()) {
                throw new ExternalServiceException("Пустой ответ от сервиса ЦБ");
            }

            if (xmlResponse != null) {
                try {
                    byte[] bytes = xmlResponse.getBytes("ISO-8859-1");
                    xmlResponse = new String(bytes, "windows-1251");
                } catch (Exception e) {
                    throw new RuntimeException("Ошибка кодировки", e);
                }
            }
            return parseXmlResponse(xmlResponse);

        } catch (Exception e) {
            throw new ExternalServiceException("Ошибка при получении курсов валют от ЦБ: " + e.getMessage(), e);
        }
    }

    private List<CurrencyRate> parseXmlResponse(String xmlContent) throws Exception {
        List<CurrencyRate> rates = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));

        NodeList valuteNodes = document.getElementsByTagName("Valute");

        for (int i = 0; i < valuteNodes.getLength(); i++) {
            Element valuteElement = (Element) valuteNodes.item(i);

            String code = valuteElement.getElementsByTagName("CharCode").item(0).getTextContent();
            String name = valuteElement.getElementsByTagName("Name").item(0).getTextContent();
            int nominal = Integer.parseInt(valuteElement.getElementsByTagName("Nominal").item(0).getTextContent());
            String valueStr = valuteElement.getElementsByTagName("Value").item(0).getTextContent().replace(',', '.');
            BigDecimal value = new BigDecimal(valueStr);

            CurrencyRate rate = new CurrencyRate(code, name, value, nominal);
            rates.add(rate);
        }

        return rates;
    }
}