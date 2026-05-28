/*=========================================================================
  Program:   OpenIGTLink4J Library
  Language:  java
  
  This software is distributed WITHOUT ANY WARRANTY; without even
  the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
  PURPOSE.  See the above copyright notices for more information.
=========================================================================*/ 

package msg.polydata;

import java.util.ArrayList;

import msg.OIGTL_DataMessage;
import util.BytesArray;
import util.Header;

/**
 *** This class creates a polydata object from bytes received or help to generate
 * bytes to send from it
 * 
 * @author Andreas Rothfuss
 * 
 */
public class PolyDataMessage extends OIGTL_DataMessage{

    /** The messages data type */
	public static final String DATA_TYPE = "POLYDATA";

	/// A pointer to the array of points.
	ArrayList<PolyDataPoint> _points;

	/// A pointer to the array of vertices.
	ArrayList<PolyDataCell>  _vertices;

	/// A pointer to the array of lines.
	ArrayList<PolyDataCell>  _lines;

	/// A pointer to the array of polygons.
	ArrayList<PolyDataCell>  _polygons;

	/// A pointer to the array of triangle strips.
	ArrayList<PolyDataCell>  _triangleStrips;

	/// A list of pointers to the attributes.
	ArrayList<PolyDataAttribute> _attributes;
 
	/**
	 *** Constructor to be used to create message to send them with this
	 * constructor you must use method addData, then CreateBody and then
	 * getBytes to send them
	 *** 
	 * @param deviceName
	 *            Device Name
	 **/
	public PolyDataMessage(String deviceName) {
		super(DATA_TYPE, deviceName);
	}
	
	/**
	 *** Method to add data to message
	 * @param points
	 * @param vertices
	 * @param lines
	 * @param polygons
	 * @param triangleStrips
	 * @param attributes
	 */
	public void addData(ArrayList<PolyDataPoint> points, ArrayList<PolyDataCell> vertices, 
			ArrayList<PolyDataCell> lines, ArrayList<PolyDataCell> polygons, 
			ArrayList<PolyDataCell> triangleStrips, ArrayList<PolyDataAttribute> attributes){
		this._points = points;
		this._vertices = vertices;
		this._lines = lines;
		this._polygons = polygons;
		this._triangleStrips = triangleStrips;
		this._attributes = attributes;		
	}
	
	/**
	 *** Method to add data to message
	 * @param binaryData_body the binary representation of the body byte[]
	 */
	public void addData(byte[] binaryData_body){
		this.UnpackBody(binaryData_body);	
	}

	/**
	 *** Method to scale the data within a message
	 * @param scalor factor to scale the x, y, and z values. Must be either a 
	 * scalar or a array of length 3
	 */
	public void scalePoints(float...scalor) {
		if (!(scalor.length == 1 || scalor.length == 3)) {
			throw new IllegalArgumentException("Scalor size must be 1 or 3");
		}
		float[] scalor_int = scalor;
		if (scalor.length == 1) {
			scalor_int = new float[] {scalor[0], scalor[0], scalor[0]};
		}
		ArrayList<PolyDataPoint> scaledPoints = new ArrayList<PolyDataPoint>();
		for (PolyDataPoint polyDataPoint : this._points) {
			float[] pos = polyDataPoint.getPosition();
			scaledPoints.add(new PolyDataPoint(
					scalor_int[0] * pos[0], 
					scalor_int[1] * pos[1], 
					scalor_int[2] * pos[2]));
		}
		this._points = scaledPoints;
	}

    /**
     *** Constructor to be used to create message from received data
     * 
     * @param header	header object
     * @param body		byte array representing the message body
     */
	public PolyDataMessage(Header header, byte body[]){
		super(header, body);
	}

	/**
	 *** To create body from body array
	 * 
	 * @return true if unpacking is ok
	 */
	@Override
	public boolean UnpackBody(byte[] body) {
		log.trace("Body size: "+ body.length + " date size: "+ body.length);
		
		BytesArray bytesArray = new BytesArray();
		bytesArray.putBytes(body);
		
		long n_points = bytesArray.getLong(4);
		
		long n_vertices = bytesArray.getLong(4);
		@SuppressWarnings("unused")
		long size_vertices = bytesArray.getLong(4);
		
		long n_lines = bytesArray.getLong(4);
		@SuppressWarnings("unused")
		long size_lines = bytesArray.getLong(4);
		
		long n_polygons = bytesArray.getLong(4);
		@SuppressWarnings("unused")
		long size_polygons = bytesArray.getLong(4);
		
		long n_triangleStrips = bytesArray.getLong(4);
		@SuppressWarnings("unused")
		long size_triangleStrips = bytesArray.getLong(4);
		
		long n_attributes = bytesArray.getLong(4);
		
		_points = new ArrayList<PolyDataPoint>();
		for (int i = 0; i < n_points; i++) {
			_points.add(new PolyDataPoint(bytesArray));		
		}
		
		_vertices = new ArrayList<PolyDataCell>();
		for (int i = 0; i < n_vertices; i++) {
			_vertices.add(new PolyDataCell(bytesArray));		
		}
		
		_lines = new ArrayList<PolyDataCell>();
		for (int i = 0; i < n_lines; i++) {
			_lines.add(new PolyDataCell(bytesArray));		
		}
		
		_polygons = new ArrayList<PolyDataCell>();
		for (int i = 0; i < n_polygons; i++) {
			_polygons.add(new PolyDataCell(bytesArray));		
		}
		
		_triangleStrips = new ArrayList<PolyDataCell>();
		for (int i = 0; i < n_triangleStrips; i++) {
			_triangleStrips.add(new PolyDataCell(bytesArray));		
		}
		
		_attributes = new ArrayList<PolyDataAttribute>();
		for (int i = 0; i < n_attributes; i++) {
			_attributes.add(new PolyDataAttribute(bytesArray));		
		}
		int attributeNameSize = 0;
		for (PolyDataAttribute attribute : _attributes) {
			attribute.setName(bytesArray);
			attributeNameSize += attribute._name.length();
		}
		if (attributeNameSize % 1 == 1) {
			bytesArray.getBytes(1);
		}
		for (PolyDataAttribute attribute : _attributes) {
			attribute.setData(bytesArray);
		}

		return true;
	}

	/**
	 *** To create body from image_header and image_data
	 *  SetTransformData must have called first
	 * 
	 *** 
	 * @return the bytes array containing the body
	 */
	@Override
	public byte[] getBody() {		
		BytesArray bytesArray = new BytesArray();
		
		bytesArray.putLong(_points.size(), 4);


		putPolyDataCellArrayMetaDataIntoByteArray(_vertices, bytesArray);
		
		putPolyDataCellArrayMetaDataIntoByteArray(_lines, bytesArray);

		putPolyDataCellArrayMetaDataIntoByteArray(_polygons, bytesArray);

		putPolyDataCellArrayMetaDataIntoByteArray(_triangleStrips, bytesArray);

		bytesArray.putLong(_attributes.size(), 4);

		for (PolyDataPoint polyDataPoint : _points) {
			bytesArray.putBytes(polyDataPoint.convertToBytes());
		}

		for (PolyDataCell polyDataCell : _vertices) {
			bytesArray.putBytes(polyDataCell.convertToBytes());
		}

		for (PolyDataCell polyDataCell : _lines) {
			bytesArray.putBytes(polyDataCell.convertToBytes());
		}

		for (PolyDataCell polyDataCell : _polygons) {
			bytesArray.putBytes(polyDataCell.convertToBytes());
		}

		for (PolyDataCell polyDataCell : _triangleStrips) {
			bytesArray.putBytes(polyDataCell.convertToBytes());
		}
		

		for (PolyDataAttribute polyDataAttribute : _attributes) {
			bytesArray.putBytes(polyDataAttribute.convertToBytesTypeAndNbOfData());
		}
		int attributeNameSize = 0;
		for (PolyDataAttribute polyDataAttribute : _attributes) {
			bytesArray.putBytes(polyDataAttribute.convertToBytesName());
			attributeNameSize += polyDataAttribute._name.length();
		}
		if (attributeNameSize % 1 == 1) {
			bytesArray.putByte(Byte.valueOf("0x00"));
		}
		for (PolyDataAttribute polyDataAttribute : _attributes) {
			bytesArray.putBytes(polyDataAttribute.convertToBytesData());
		}
		
		return bytesArray.getBytes();
	}

	private void putPolyDataCellArrayMetaDataIntoByteArray(ArrayList<PolyDataCell> polyDataCellArray, 
			BytesArray bytesArray) {
		long size;
		bytesArray.putLong(polyDataCellArray.size(), 4);
		size = polyDataCellArray.size()*4;
		for (PolyDataCell polyDataCell : polyDataCellArray) {
			size += polyDataCell._pointIndices.size()*4;
		}
		bytesArray.putLong(size, 4);
	}

}
