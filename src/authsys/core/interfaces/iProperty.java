package authsys.core.interfaces;

import authsys.core.types.Type;
import authsys.exceptions.UnsupportedOperatorException;

/**
 * An interface defining properties.
 * @author Russell Louks
 * @version 1.0
 */
public interface iProperty
{
  /**
   * Gets the ID of the property.
   * @param propertyName the name of the property.
   * @return a the ID of the property.
   */  
  int getID(String propertyName);
  
  /**
   * Gets the property specified by the property id
   * and an array of Type arguments.
   * @param propID the property id.
   * @param arguments an array of Type arguments.
   * @throws UnsupportedOperatorException when the property is not supported.
   * @return a the Type returned by the property.
   */  
  Type getProperty(int propID, Type[] arguments) throws UnsupportedOperatorException;
}