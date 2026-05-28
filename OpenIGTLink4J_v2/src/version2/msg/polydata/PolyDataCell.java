package msg.polydata;

import java.util.ArrayList;

import util.BytesArray;

public class PolyDataCell {

	/// The point indices
	ArrayList<Long> _pointIndices;

	/**
	 *** Constructor to be used to create a polydata cell from 
	 * binary representation
	 * @param bytesArray
	 */
	public PolyDataCell(BytesArray bytesArray) {
		long n_pointIdices = bytesArray.getLong(4);
		
		_pointIndices = new ArrayList<Long>();
		for (int i = 0; i < n_pointIdices; i++) {
			_pointIndices.add(bytesArray.getLong(4));		
		}
	}

	/**
	 *** To create binary representation
	 *
	 * @return the bytes array containing the binary representation
	 */
    public byte[] convertToBytes() {
        BytesArray bytesArray = new BytesArray();
	    
        bytesArray.putLong(_pointIndices.size(), 4);
        for (Long pointIndex : _pointIndices) {
            bytesArray.putLong(pointIndex, 4);
		}
	    
	    return bytesArray.getBytes();
	}
}
