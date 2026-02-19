package msg.polydata;

import msg.point.PointElement;
import util.BytesArray;

public class PolyDataPoint {
	
	/** Position of the {@link PointElement} */
	protected float[] position = new float[3];

	/**
	 *** Constructor to be used to create a polydata point
	 * @param x
	 * @param y
	 * @param z
	 */
	public PolyDataPoint(float x, float y, float z) {
		this.setPosition(x, y, z);
	}

	/**
	 *** Constructor to be used to create a polydata point from 
	 * binary representation
	 * @param bytesArray
	 */
	public PolyDataPoint(BytesArray bytesArray) {
		this(
				(float) bytesArray.getDouble(4),
			    (float) bytesArray.getDouble(4), 
			    (float) bytesArray.getDouble(4)
		    );
	}

	/**
	 * To set the entry position
	 * 
	 * @param x
	 * 		the x-coordinate of the {@link PointElement}
	 * @param y
	 * 		the y-coordinate of the {@link PointElement}
	 * @param z
	 * 		the z-coordinate of the {@link PointElement}
	 */
    protected void setPosition(float x, float y, float z){
        this.position[0] = x;
        this.position[1] = y;
        this.position[2] = z;
    }
	
	/**
	 * @return the position
	 */
	public float[] getPosition() {
		return position;
	}


	/**
	 *** To create binary representation
	 *
	 * @return the bytes array containing the binary representation
	 */
    public byte[] convertToBytes() {
        BytesArray bytesArray = new BytesArray();
	    
	    bytesArray.putDouble(this.position[0], 4);
	    bytesArray.putDouble(this.position[1], 4);
	    bytesArray.putDouble(this.position[2], 4);
	    
	    return bytesArray.getBytes();
	}
}
