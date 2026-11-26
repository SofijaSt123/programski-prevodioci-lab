package laboratorijska1;
import java.util.Hashtable;

public class KWTable {
	private Hashtable mTable;
	public KWTable()
	{
		mTable = new Hashtable();
		mTable.put("main", new Integer(sym.MAIN));
		mTable.put("int", new Integer(sym.INT));
		mTable.put("char", new Integer(sym.CHAR));
		mTable.put("float", new Integer(sym.FLOAT));
		mTable.put("case", new Integer(sym.CASE));
		mTable.put("when", new Integer(sym.WHEN));
	}

	public int find(String keyword)
	{
		Object symbol = mTable.get(keyword);
		if (symbol != null)
			return ((Integer)symbol).intValue();
		
		return sym.ID;
	}
	
}
