/*=========================================================================
  Program:   OpenIGTLink4J Library
  Language:  java
  
  Copyright (c) Fraunhofer IPA. All rights reserved.
  
  This software is distributed WITHOUT ANY WARRANTY; without even
  the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
  PURPOSE.  See the above copyright notices for more information.
=========================================================================*/ 
 
package msg.polydata;

/**
 * Enumeration representing the polydata cell types types as specified 
 * in the type value of the trajectory message
 * https://github.com/openigtlink/OpenIGTLink/blob/master/Documents/Protocol/polydata.md 
 * 
 * @author Andreas Rothfuss
 *
 */
public enum POLYDATA_CELL_TYPE {
    /** Scalars */
	POINT_SCALAR(0x00),
    /** Vectors */
	POINT_VECTOR(0x01),
    /** scalars */
	POINT_NORMAL(0x02),
    /** Tensors */
	POINT_TENSOR(0x03),
    /** RGBA */
	POINT_RGBA  (0x04),
    UNUSED0(0x05),
    UNUSED1(0x06),
    UNUSED2(0x07),
    UNUSED3(0x08),
    UNUSED4(0x09),
    UNUSED5(0x0A),
    UNUSED6(0x0B),
    UNUSED7(0x0C),
    UNUSED8(0x0D),
    UNUSED9(0x0E),
    /** Scalars */
	CELL_SCALAR (0x10),
    /** Vectors */
	CELL_VECTOR (0x11),
    /** Normals */
	CELL_NORMAL (0x12),
    /** Tensors */
	CELL_TENSOR (0x13),
    /** RGBA */
	CELL_RGBA   (0x14);

	/** code for the type as specified in 
	 * https://github.com/openigtlink/OpenIGTLink/blob/master/Documents/Protocol/polydata.md  */
	public final byte code;
	
	POLYDATA_CELL_TYPE(int code){
    	if (code == ordinal())
    		this.code = (byte) ordinal();
    	else
    		throw new IllegalArgumentException();
    }

	/**
	 * To get the {@link TRAJ_TYPE} from (serialized) value
	 * 
	 * @param value
	 * 		value to get the trajectory type from
	 * @return
	 * 		the {@link TRAJ_TYPE}
	 * @throws IllegalArgumentException
	 * 		if value doesn't correspond to any known trajectory type
	 */
    public static POLYDATA_CELL_TYPE fromValue(int value) throws IllegalArgumentException {
        try{
            return POLYDATA_CELL_TYPE.values()[value];
        }catch( ArrayIndexOutOfBoundsException e ) {
            throw new IllegalArgumentException("Unknown enum value :"+ value);
        }
    }
	

}
