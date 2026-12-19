package ozpasyazilim.utils.fiDbOrm;


import ozpasyazilim.utils.fiContainers.Fkb;

import java.util.*;

public class FicList extends ArrayList<FiCol>{

	Map<String, FiCol> mapCols;
	Fkb fkbParams;

	public FicList() {
	}

	public FicList(Collection<? extends FiCol> c) {
		super(c);
	}

	public static FicList bui() {
		FicList ficList = new FicList();
		return ficList;
	}

  public static FicList bui(FiCol ...fiCols) {
    FicList ficList = new FicList();
    ficList.addAll(Arrays.asList(fiCols));
    return ficList;
  }

  public FicList addField(Object field) {
		FiCol fiTableCol = new FiCol(field.toString());
		add(fiTableCol);
		return this;
	}

	public FicList addFieldManual(Object field, Object header) {
		FiCol fiTableCol = new FiCol(field.toString(),header.toString());
		add(fiTableCol);
		return this;
	}

	public FicList addFields(Object... field) {
		for (Object fieldName : field) {
			FiCol fiTableCol = new FiCol(fieldName.toString());
			add(fiTableCol);
		}
		return this;
	}

	public FicList buiAdd(FiCol ...fiCols) {
		for (FiCol fiCol : fiCols) {
			add(fiCol);
		}
		return this;
	}

	public FicList buiAdd(Object fieldName, String headerName) {
		if(fieldName==null) return this;
		FiCol fiTableCol = new FiCol(fieldName.toString(), headerName);
		add(fiTableCol);
		return this;
	}

	@Override
	public boolean add(FiCol fiTableCol) {
		getMapColsInit().put(fiTableCol.getFcTxFieldName(), fiTableCol);
		return super.add(fiTableCol);
	}

	// URFIX alan üzerinden degil, istenildiğinde oluşturulan bir map yapılmalı (alan kaldırılmalı)
	public Map<String, FiCol> getMapColsInit() {
		if (mapCols == null) {
			mapCols = new HashMap<>();
		}
		return mapCols;
	}

	public Map<String, FiCol> formMapCols() {
		Map<String, FiCol> mapCols = new HashMap<>();
		this.forEach(fiCol -> mapCols.put(fiCol.getFcTxFieldName(),fiCol));
		return mapCols;
	}

	public void setMapCols(Map<String, FiCol> mapCols) {
		this.mapCols = mapCols;
	}

	public FiCol getFiColByField(String txFieldName) {

		for (FiCol fiCol : this) {
			if (fiCol.getFcTxFieldName().equalsIgnoreCase(txFieldName)) return fiCol;
		}

		return null;
	}

	public void addWithFkb(FiCol fiCol,Object value) {
		add(fiCol);
		getFkbParamsInit().addFieldDb(fiCol, value);
	}

	public Fkb getFkbParams() {
		return fkbParams;
	}

	public Fkb getFkbParamsInit() {
		if (this.fkbParams == null) {
			this.fkbParams = new Fkb();
		}
		return fkbParams;
	}

	public void setFkbParams(Fkb fkbParams) {
		this.fkbParams = fkbParams;
	}

  public void addFic(FiCol fiCol) {
		add(fiCol);
  }


  //	public void equalsKey(String txKey, Object value) {
//
//		Map<String, FiCol> fiColMap = formMapCols();
//
//		if (fiColMap.containsKey(txKey)) {
//			FiCol fiCol = fiColMap.get(txKey);
//
//
//		}
//
//	}

//	public void addWitHeader(FiCol fiCol, String txHeaderName) {
//
//	}

}
