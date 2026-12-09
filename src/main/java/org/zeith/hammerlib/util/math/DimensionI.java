package org.zeith.hammerlib.util.math;

import java.beans.Transient;

public class DimensionI
{
	/**
	 * The width dimension; negative values can be used.
	 *
	 * @serial
	 * @see #getSize
	 * @see #setSize
	 * @since 1.0
	 */
	public int width;
	
	/**
	 * The height dimension; negative values can be used.
	 *
	 * @serial
	 * @see #getSize
	 * @see #setSize
	 * @since 1.0
	 */
	public int height;
	
	/**
	 * Creates an instance of {@code Dimension} with a width
	 * of zero and a height of zero.
	 */
	public DimensionI()
	{
		this(0, 0);
	}
	
	/**
	 * Creates an instance of {@code Dimension} whose width
	 * and height are the same as for the specified dimension.
	 *
	 * @param d
	 * 		the specified dimension for the
	 *        {@code width} and
	 *        {@code height} values
	 */
	public DimensionI(DimensionI d)
	{
		this(d.width, d.height);
	}
	
	/**
	 * Constructs a {@code Dimension} and initializes
	 * it to the specified width and specified height.
	 *
	 * @param width
	 * 		the specified width
	 * @param height
	 * 		the specified height
	 */
	public DimensionI(int width, int height)
	{
		this.width = width;
		this.height = height;
	}
	
	/**
	 * {@inheritDoc}
	 *
	 * @since 1.2
	 */
	public double getWidth()
	{
		return width;
	}
	
	/**
	 * {@inheritDoc}
	 *
	 * @since 1.2
	 */
	public double getHeight()
	{
		return height;
	}
	
	/**
	 * Sets the size of this {@code Dimension} object to
	 * the specified width and height in double precision.
	 * Note that if {@code width} or {@code height}
	 * are larger than {@code Integer.MAX_VALUE}, they will
	 * be reset to {@code Integer.MAX_VALUE}.
	 *
	 * @param width
	 * 		the new width for the {@code Dimension} object
	 * @param height
	 * 		the new height for the {@code Dimension} object
	 *
	 * @since 1.2
	 */
	public void setSize(double width, double height)
	{
		this.width = (int) Math.ceil(width);
		this.height = (int) Math.ceil(height);
	}
	
	/**
	 * Gets the size of this {@code Dimension} object.
	 * This method is included for completeness, to parallel the
	 * {@code getSize} method defined by {@code Component}.
	 *
	 * @return the size of this dimension, a new instance of
	 * {@code Dimension} with the same width and height
	 */
	@Transient
	public DimensionI getSize()
	{
		return new DimensionI(width, height);
	}
	
	/**
	 * Sets the size of this {@code Dimension} object to the specified size.
	 * This method is included for completeness, to parallel the
	 * {@code setSize} method defined by {@code Component}.
	 *
	 * @param d
	 * 		the new size for this {@code Dimension} object
	 */
	public void setSize(DimensionI d)
	{
		setSize(d.width, d.height);
	}
	
	/**
	 * Sets the size of this {@code Dimension} object
	 * to the specified width and height.
	 * This method is included for completeness, to parallel the
	 * {@code setSize} method defined by {@code Component}.
	 *
	 * @param width
	 * 		the new width for this {@code Dimension} object
	 * @param height
	 * 		the new height for this {@code Dimension} object
	 */
	public void setSize(int width, int height)
	{
		this.width = width;
		this.height = height;
	}
	
	/**
	 * Checks whether two dimension objects have equal values.
	 */
	@Override
	public boolean equals(Object obj)
	{
		if(obj instanceof DimensionI)
		{
			DimensionI d = (DimensionI) obj;
			return (width == d.width) && (height == d.height);
		}
		return false;
	}
	
	/**
	 * Returns the hash code for this {@code Dimension}.
	 *
	 * @return a hash code for this {@code Dimension}
	 */
	@Override
	public int hashCode()
	{
		int sum = width + height;
		return sum * (sum + 1) / 2 + width;
	}
	
	/**
	 * Returns a string representation of the values of this
	 * {@code Dimension} object's {@code height} and
	 * {@code width} fields. This method is intended to be used only
	 * for debugging purposes, and the content and format of the returned
	 * string may vary between implementations. The returned string may be
	 * empty but may not be {@code null}.
	 *
	 * @return a string representation of this {@code Dimension}
	 * object
	 */
	@Override
	public String toString()
	{
		return getClass().getName() + "[width=" + width + ",height=" + height + "]";
	}
}
