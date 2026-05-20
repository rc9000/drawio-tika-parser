package com.netnea.tika.drawio;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.AbstractParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.XHTMLContentHandler;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

public class DrawioValueParser extends AbstractParser {
    private static final long serialVersionUID = 1L;

    public static final MediaType DRAWIO = MediaType.application("vnd.jgraph.mxfile");
    private static final Set<MediaType> SUPPORTED_TYPES = Set.of(DRAWIO);

    @Override
    public Set<MediaType> getSupportedTypes(ParseContext context) {
        return SUPPORTED_TYPES;
    }

    @Override
    public void parse(InputStream stream, org.xml.sax.ContentHandler handler, Metadata metadata,
                      ParseContext context) throws IOException, SAXException, TikaException {
        metadata.set(Metadata.CONTENT_TYPE, DRAWIO.toString());

        XHTMLContentHandler xhtml = new XHTMLContentHandler(handler, metadata);
        xhtml.startDocument();

        XMLReader reader = newXmlReader();
        reader.setContentHandler(new DefaultHandler() {
            @Override
            public void startElement(String uri, String localName, String qName,
                                     Attributes attributes) throws SAXException {
                String elementName = localName == null || localName.isEmpty() ? qName : localName;
                if (!"mxCell".equals(elementName)) {
                    return;
                }

                String rawValue = attributes.getValue("value");
                String text = toPlainText(rawValue);
                if (!text.isEmpty()) {
                    xhtml.element("p", text);
                }
            }
        });
        reader.parse(new InputSource(stream));

        xhtml.endDocument();
    }

    private static XMLReader newXmlReader() throws TikaException {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            setFeatureIfSupported(factory, "http://apache.org/xml/features/disallow-doctype-decl", true);
            setFeatureIfSupported(factory, "http://xml.org/sax/features/external-general-entities", false);
            setFeatureIfSupported(factory, "http://xml.org/sax/features/external-parameter-entities", false);
            return factory.newSAXParser().getXMLReader();
        } catch (ParserConfigurationException | SAXException e) {
            throw new TikaException("Could not initialize secure XML parser", e);
        }
    }

    private static void setFeatureIfSupported(SAXParserFactory factory, String feature, boolean value)
            throws ParserConfigurationException, SAXException {
        try {
            factory.setFeature(feature, value);
        } catch (ParserConfigurationException | SAXException ignored) {
            // Keep parsing on XML implementations that do not expose this hardening flag.
        }
    }

    private static String toPlainText(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return "";
        }

        Document document = Jsoup.parseBodyFragment(rawValue);
        return document.text().replace('\u00A0', ' ').trim();
    }
}
