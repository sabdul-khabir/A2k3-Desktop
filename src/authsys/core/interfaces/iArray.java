package authsys.core.interfaces;

import authsys.core.types.Type;

/**
 * Interface to be implemented by Array type classes.
 * @author Russell Louks
 * @version 1.0
 */
public interface iArray
{
  /**
   * Sets the dimension sizes of the Array
   * @param dimensions the number of dimensions.
   */  
  public void setSize(int[] dimensions);

  /**
   * Gets the dimension sizes of the Array
   * @param dimensions the number of dimensions.
   */  
  public int[] getSize();
  
  /**
   * Gets the size of the specified dimension of the Array.
   * @param dimension the dimension to retrieve the size of.
   * @return a the size of the specified dimension.
   */  
  public int  getSize(int dimension);
  
  /**
   * Gets element at the specified indicies.
   * @param indexes the index at which to retrieve the element.
   * @return a the Type.
   */  
  public Type getElement(int[] indexes);

}