package authsys.core.interfaces;

import authsys.core.types.Type;
import authsys.exceptions.MismatchedTypeException;

/**
 * An interface defining operators on <core>authsys.core.Type</code>.
 * @author Blake Stearman
 * @version 1.0
 */
public interface iOperator
{
  /* Unary operators */
  /**
   * Checks whether the Type evaluates to true or false.
   * @return a the boolean value of Type.
   */
  boolean bool();

  /**
   * Modifies the value of the type to it's inverse (Applicable to numeric types).
   * @return a boolean from the resulting comparison.
   */
  void negate() throws MismatchedTypeException;  
  
  /* Binary operators */
  /**
   * Adds the rhs to the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void add(Type rhs) throws MismatchedTypeException;
  
  /**
   * Subtracts the rhs from the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void subtract(Type rhs) throws MismatchedTypeException;
  
  /**
   * Multiplies the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void multiply(Type rhs) throws MismatchedTypeException;
  
  /**
   * Divides the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void divide(Type rhs) throws MismatchedTypeException;
  
  /**
   * Modulos the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void modulo(Type rhs) throws MismatchedTypeException;
  
  /**
   * Assigns the rhs to the lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  void assign(Type rhs) throws MismatchedTypeException;
  
  /* Relational operators */
  /**
   * Checks if the rhs and lhs are equal.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  boolean equals(Type rhs) throws MismatchedTypeException;
  
  /**
   * Checks if the lhs is less than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types
   * @return a boolean from the resulting comparison.
   */
  boolean lessThan(Type rhs) throws MismatchedTypeException;
  
  /**
   * Checks if the lhs is less than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  boolean lessThanEqualTo(Type rhs) throws MismatchedTypeException;
  
  /**
   * Checks if the lhs if greater than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  boolean greaterThan(Type rhs) throws MismatchedTypeException;
  
  /**
   * Checks if the lhs is greater than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  boolean greaterThanEqualTo(Type rhs) throws MismatchedTypeException;
}