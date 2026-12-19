package ozpasyazilim.utils.fiDbOrm;

public interface IFxTableCol<EntClazz> {

	FiCol<EntClazz> getRefFiCol();

	void setRefFiCol(FiCol<EntClazz> fiTableCol);

}
