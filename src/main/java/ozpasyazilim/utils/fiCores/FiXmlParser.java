package ozpasyazilim.utils.fiCores;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import org.apache.commons.io.IOUtils;
import org.joox.JOOX;
import org.joox.Match;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.FkbList;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.fiContainers.Fdr;
import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.OzColType;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.joox.JOOX.$;

/**
 * v1 Entity'e parse eklendi
 * v2 2026-08-07 FkbList'e parse eklendi. XmlChild gibi türlerin testi yapılmadı (parseMatchToEntityWithOneChildFkb metodunda)
 */
public class FiXmlParser {

	public static FiXmlParser bui() {
		return new FiXmlParser();
	}

	public static void main(String[] args) {


	}

	public <T> void parseXmlElement(File file, String elementName, List<FiCol> listColumn, List<T> listData, Class<T> clazz) {

		if (listData == null) return;

		Match $xmldom = openXmlFile(file);

		$xmldom.find(elementName).forEach(
				xmlElement -> {
					T objectt = parseXmlElementToEntity(xmlElement, listColumn, clazz);
					if (objectt != null) listData.add(objectt);
				});

	}

	public List<String> parseXmlTagsElement(File file, String elementName) {

		//if (listData == null) return;

		//Loghelper.get(getClass()).debug("Element Name:"+elementName);
		//Loghelper.get(getClass()).debug("File Name:"+file.getName());

		List<String> tagList = new ArrayList<>();

		// xml ana iskeleti
		Match $xmldom = openXmlFile(file);

		Match first = $xmldom.find(elementName).first();
//		tagList.add(first.find("LNGKOD").text());

		first.children().forEach(xmlElement -> {
			//Loghelper.get(getClass()).debug(FiConsole.logMain($(xmlElement)));
			tagList.add($(xmlElement).tag());
		});

		//Loghelper.get(getClass()).debug(FiConsole.logStringList(tagList));

		return tagList;
	}

	public Boolean existTagWithValue(File file, String txElementName, String txChildElementName, String txValue) {

		//Loghelper.get(getClass()).debug("Element Name:"+elementName);
		//Loghelper.get(getClass()).debug("File Name:"+file.getName());

		// xml ana iskeleti
		Match $xmldom = openXmlFile(file);

		BooleanProperty boFound = new SimpleBooleanProperty(false);
		for (Element xmlParentElement : $xmldom.find(txElementName)) {
			if ($(xmlParentElement).find(txChildElementName).text().trim().equals(txValue.trim())) {
				boFound.setValue(true);
				break;
			}
		}

		return boFound.getValue();
	}

	public static <EntPrmClazz> EntPrmClazz findEntity(File file, String txElementName, String txKeyElementName, String txKeyElementValue, Class<EntPrmClazz> clazz, List<FiCol> listEntCols) {

		//Loghelper.get(getClass()).debug("Element Name:"+elementName);
		//Loghelper.get(getClass()).debug("File Name:"+file.getName());

		// xml ana iskeleti
		Match $xmldom = openXmlFile(file);

//		BooleanProperty boFound = new SimpleBooleanProperty(false);

		for (Element xmlParentElement : $xmldom.find(txElementName)) {

			if ($(xmlParentElement).find(txKeyElementName).text().trim().equals(txKeyElementValue.trim())) {

				EntPrmClazz entPrmClazz = parseMatchToEntityWithOneChild($(xmlParentElement), listEntCols, clazz, false, null);
				return entPrmClazz;
//				boFound.setValue(true);
//				break;
			}
		}

		return null;
	}

	public static Match openXmlFile(File file) {

		Match $xmldom = null;

		try {
			$xmldom = $(file); // $xmldom match objesi
		} catch (SAXException e) {
			Loghelper.get(FiXmlParser.class).error("Hata :" + FiException.exTosMain(e));
		} catch (IOException e) {
			Loghelper.get(FiXmlParser.class).error("Hata :" + FiException.exTosMain(e));
		}

		return $xmldom;
	}

	public static Match openXml(String txXml) {
		Match $matchDoc = null;
		try {
			InputStream targetStream = IOUtils.toInputStream(txXml, StandardCharsets.UTF_8);
			Document document = JOOX.builder().parse(targetStream); // $matchDoc match objesi
			$matchDoc = $(document); //.find("root");
			return $matchDoc;
		} catch (SAXException | IOException ex) {
			Loghelper.get(FiXmlParser.class).error("Hata :" + FiException.exTosMain(ex));
		}

        return null;
	}

	public <T> void parseXmlElementToList(Match xmldom, List<FiCol> listColumn, List<T> listData, String elementName, Class<T> clazz) {

		xmldom.find(elementName).forEach(
				xmlElement -> {
					T objectt = parseXmlElementToEntity(xmlElement, listColumn, clazz);
					if (objectt != null) listData.add(objectt);
				});

	}

	public <T> T parseXmlElementToEntity(Element xmlElement, List<FiCol> listColumn, Class<T> clazz) {

		T objectt = new FiReflection().generateObject(clazz);

		for (int colidx = 0; colidx < listColumn.size(); colidx++) {

			FiCol ozTableCol = listColumn.get(colidx);

			String text = $(xmlElement).find(ozTableCol.getFcTxHeader()).text();
			//println(" CellValue:"+text);
			FiReflection.setterForString(objectt, ozTableCol, text);

		}

		return objectt;
	}

	/**
	 * @param xmlMatch
	 * @param listColumn
	 * @param clazz
	 * @param boChildSameClassCheck Çocuk elementi aynı sınıfa sahipse,aynı entity üzerine yazmaya devam eder.
	 * @param entity
	 * @param <EntClazz>
	 * @return
	 */
	public static <EntClazz> EntClazz parseMatchToEntityWithOneChild(Match xmlMatch, List<FiCol> listColumn, Class<EntClazz> clazz, Boolean boChildSameClassCheck, EntClazz entity) {

		if (entity == null) entity = FiReflection.generateObject(clazz);

		for (int colidx = 0; colidx < listColumn.size(); colidx++) {

			// L1 means Layer1 or Parent
			FiCol fiColParent = listColumn.get(colidx);

			if (fiColParent.getColTypeNtn() == OzColType.XmlChildList) {

				List listChildren = parseMatchElementToList(xmlMatch, fiColParent.getFcTxHeader(), fiColParent.getListChildCol(), fiColParent.getChildClazz(), false);
				FiReflection.setProperty(entity, fiColParent.getFcTxFieldName(), listChildren);
				continue;
			}

			if (fiColParent.getColTypeNtn() == OzColType.XmlChild) {

				Match elementChild = xmlMatch.find(fiColParent.getFcTxHeader());

				if (FiBool.isTrue(boChildSameClassCheck) && fiColParent.getChildClazz().equals(clazz)) {
					parseMatchToEntityWithOneChild(elementChild, fiColParent.getListChildCol(), fiColParent.getChildClazz(), boChildSameClassCheck, entity);

				} else {
					Object objChild = parseMatchToEntityWithOneChild(elementChild, fiColParent.getListChildCol(), fiColParent.getChildClazz(), boChildSameClassCheck, null);
					FiReflection.setProperty(entity, fiColParent.getFcTxFieldName(), objChild);
				}

				continue;
			}

			if (fiColParent.getColGenTypeNtn().equals(OzColType.XmlAttribute)) {
				String text = xmlMatch.attr(fiColParent.getFcTxHeader());
				FiReflection.setterForString(entity, fiColParent, text);
//			Loghelper.get(FiXmlParser.class).debug("Attr HeaderName:"+ fiColParent.getHeaderName());
//			Loghelper.get(FiXmlParser.class).debug("Attr Value:" + text);
				continue;
			}

			//Loghelper.get(FiXmlParser.class).debug("HeaderName:"+ fiColParent.getHeaderName());

			Match elementChild = xmlMatch.find(fiColParent.getFcTxHeader());
			String text = elementChild.text();
			FiReflection.setterForString(entity, fiColParent, text);
		}

		return entity;
	}

	public static <EntClazz> Fdr<List<EntClazz>> parseXmlFileToEntityListWithChild(File fileXml, String txSelectorTag, List<FiCol> listColumn, Class<EntClazz> clazz) {

		//Loghelper.get(FiXmlParser.class).debug("parseXmlToEntityListWithChild");

		Fdr<List<EntClazz>> fdrResult = new Fdr<>();
		Match xmlRoot = FiXmlParser.openXmlFile(fileXml);

		List<EntClazz> entClazzes = parseMatchElementToList(xmlRoot, txSelectorTag, listColumn, clazz, false);
		fdrResult.setValue(entClazzes);

		fdrResult.setFdBoResult(true);
		return fdrResult;

	}

	public static <EntClazz> List<EntClazz> parseMatchElementToList(String txXml, String txSelectorTag, List<FiCol> fiColList, Class<EntClazz> clazz) {
		return parseMatchElementToList(openXml(txXml), txSelectorTag, fiColList, clazz, false);
	}

	/**
	 *
	 * @param txXml
	 * @param txSelectorTag
	 * @param fiColList
	 * @param clazz
	 * @param boChildSameClassCheck Çocuk elementi aynı sınıfa sahipse,aynı entity üzerine yazmaya devam eder.
	 * @return
	 * @param <EntClazz>
	 */
	public static <EntClazz> List<EntClazz> parseMatchElementToList(String txXml, String txSelectorTag, List<FiCol> fiColList, Class<EntClazz> clazz, Boolean boChildSameClassCheck) {
		return parseMatchElementToList(openXml(txXml), txSelectorTag, fiColList, clazz, boChildSameClassCheck);
	}

	public static <EntClazz> List<EntClazz> parseMatchElementToList(Match xmlMatch, String txSelectorTag, List<FiCol> fiColList, Class<EntClazz> clazz, Boolean boChildSameClassCheck) {

		if (xmlMatch == null) return new ArrayList<>();

		List<EntClazz> dataList = new ArrayList<>();

		for (Element xmlElement : xmlMatch.find(txSelectorTag)) {
			EntClazz entity = FiXmlParser.parseMatchToEntityWithOneChild($(xmlElement), fiColList, clazz, boChildSameClassCheck, null);
			dataList.add(entity);
		}

		return dataList;
	}

	/**
	 * @param txXml xml
	 * @param fiColList xml alanları ( fieldName (tag değerinin yazılacağı alan), header : Xml Tag Alanı )
	 * @param boWriteChildToParent çocuk elementi parent entity'i üzerine yazılsın mı
	 * @return FkbList
	 */
	public static FkbList parseXmlToFkbList(String txXml, String txSelectorTag, List<FiCol> fiColList, Boolean boWriteChildToParent) {
		return parseMatchElementToFkbList(openXml(txXml), txSelectorTag, fiColList, boWriteChildToParent);
	}

	/**
	 * @param xmlMatch
	 * @param ficList xml alanları ( fieldName (tag değerinin yazılacağı alan), header : Xml Tag Alanı )
	 * @param boWriteChildToParent çocuk elementi parent entity'i üzerine yazılsın mı
	 * @return
	 */
	private static FkbList parseMatchElementToFkbList(Match xmlMatch, String txSelectorTag, List<FiCol> ficList, Boolean boWriteChildToParent) {

		if (xmlMatch == null) return new FkbList();

		FkbList fkbList = new FkbList();

		for (Element xmlElement : xmlMatch.find(txSelectorTag)) {
			Fkb entity = FiXmlParser.parseMatchToEntityWithOneChildFkb($(xmlElement), ficList, boWriteChildToParent, null);
			//Loghelper.get(FiXmlParser.class).debug(FiConsole.textFkb(entity));
			fkbList.add(entity);
		}

		return fkbList;
	}

	/**
	 * @param xmlMatch
	 * @param listColumn xml alanları ( fieldName (tag değerinin yazılacağı alan), header : Xml Tag Alanı )
	 * @param boWriteChildToParent çocuk elementi parent entity'i üzerine yazılsın mı
	 * @param fkbEntity
	 * @return
	 */
	public static Fkb parseMatchToEntityWithOneChildFkb(Match xmlMatch, List<FiCol> listColumn, Boolean boWriteChildToParent, Fkb fkbEntity) {

		if (fkbEntity == null) fkbEntity = new Fkb();

		for (int colidx = 0; colidx < listColumn.size(); colidx++) {

			// L1 means Layer1 or Parent
			FiCol ficL1 = listColumn.get(colidx);

			if (ficL1.getColTypeNtn() == OzColType.XmlChildList) {
				FkbList listChildren = parseMatchElementToFkbList(xmlMatch, ficL1.getFcTxHeader(), ficL1.getListChildCol(), false);
				FiReflection.setProperty(fkbEntity, ficL1.getFcTxFieldName(), listChildren);
				continue;
			}

			if (ficL1.getColTypeNtn() == OzColType.XmlChild) {

				Match elementChild = xmlMatch.find(ficL1.getFcTxHeader());

				// çocuk elementleri - parent objesine yazılsın mı
				if (FiBool.isTrue(boWriteChildToParent)) {
					parseMatchToEntityWithOneChildFkb(elementChild, ficL1.getListChildCol(), boWriteChildToParent, fkbEntity);
				} else {
					Fkb fkbChild = parseMatchToEntityWithOneChildFkb(elementChild, ficL1.getListChildCol(), boWriteChildToParent, null);
					FiReflection.setProperty(fkbEntity, ficL1.getFcTxFieldName(), fkbChild);
				}

				continue;
			}

			if (ficL1.getColGenTypeNtn().equals(OzColType.XmlAttribute)) {
				String text = xmlMatch.attr(ficL1.getFcTxHeader());
				FiReflection.setterForString(fkbEntity, ficL1, text);
//			Loghelper.get(FiXmlParser.class).debug("Attr HeaderName:"+ ficL1.getHeaderName());
//			Loghelper.get(FiXmlParser.class).debug("Attr Value:" + text);
				continue;
			}

			//Loghelper.get(FiXmlParser.class).debug("HeaderName-XmlElement:"+ ficL1.getHeaderName());

			//Varsayılan olarak, header değerinde, xml elementin değeri okunur
			Match elementChild = xmlMatch.find(ficL1.getFcTxHeader());
			String text = elementChild.text();
			FiReflection.setterForString(fkbEntity, ficL1, text);
		}

		return fkbEntity;
	}

}