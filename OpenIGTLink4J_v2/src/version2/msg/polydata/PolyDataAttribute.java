package msg.polydata;

import util.BytesArray;

public class PolyDataAttribute {

	/// The attribute type.
	POLYDATA_CELL_TYPE _type;

	/// The attribute type.
	long _nbOfData;

  	/// The name of the attribute.
	String _name;

	/// The list of attributes.
	float[] _data;
	
	/**
	 *** Constructor to be used to create a polydata attribute
	 * @param bytesArray
	 */
	public PolyDataAttribute(BytesArray bytesArray) {
		_type = POLYDATA_CELL_TYPE.fromValue((int)bytesArray.getLong(2));
		_nbOfData = bytesArray.getLong(4);
	}

	/**
	 *** To create binary representation of type and nbOfData
	 *
	 * @return the bytes array containing the binary representation
	 */
    public byte[] convertToBytesTypeAndNbOfData() {
        BytesArray bytesArray = new BytesArray();
	    
        bytesArray.putLong(_type.code, 2);
        bytesArray.putLong(_nbOfData, 4);
	    
	    return bytesArray.getBytes();
	} 

	/**
	 *** To create binary representation of name
	 *
	 * @return the bytes array containing the binary representation
	 */
    public byte[] convertToBytesName() {
        BytesArray bytesArray = new BytesArray();
	    
        bytesArray.putString(_name);
        bytesArray.putByte(Byte.valueOf("0x00"));
	    
	    return bytesArray.getBytes();
	} 

	/**
	 *** To create binary representation of data
	 *
	 * @return the bytes array containing the binary representation
	 */
    public byte[] convertToBytesData() {
        BytesArray bytesArray = new BytesArray();
	    
        for (int i = 0; i < _data.length; i++) {
            bytesArray.putDouble(_data[i], 4);
		}
	    
	    return bytesArray.getBytes();
	}
	
	/**
	 * @param bytesArray
	 */
	void setName(BytesArray bytesArray) {
		_name = bytesArray.getString(255, true);
	}
	
	/**
	 * @param bytesArray
	 */
	void setData(BytesArray bytesArray) {
		_data = new float[(int) _nbOfData];
		for (int i = 0; i < _data.length; i++) {
			_data[i] = (float)bytesArray.getDouble(4);
		}
	}
}
