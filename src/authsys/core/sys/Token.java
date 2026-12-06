package authsys.core.sys;
/*
 * Token.java
 *
 * Created on February 17, 2002, 12:06 AM
 */


/**
 * Does
 * @author Tommy Gigler
 * @version 1
 */
public class Token extends Object
{

  /** Creates new Token */
  public Token()
  {
  }

  /**
   * Checks
   * @param token is a token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isArithmeticOperator(String token)
  {
    if(token.equals("+") || token.equals("-")) return true;
    else return false;
  }

  /**
   * Checks
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isBool(String token)
  {
    if(token.equals("true") || token.equals("false")) return true;
    else return false;
  }


  /**
   * Checks
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isLogicalOperator(String token)
  {
    if(token.equals("&") || token.equals("|")) return true;
    else return false;
  }

  /**
   * Checks
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isMultiplicationOperator(String token)
  {
    if(token.equals("*") || token.equals("/") || token.equals("%")) return true;
    else return false;
  }

  /**
   * Checks
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isRelationalOperator(String token)
  {
    if(token.equals("<") || token.equals(">") || token.equals("<=")
    || token.equals(">=") || token.equals("!=") || token.equals("=="))
      return true;
    else return false;
  }

  /**
   * Checks
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isID(String token)
  {
    if(token.length() == 0) return false;
    for(int i = 0 ; i < token.length() ; ++i)
    {
      if(i == 0 && !(token.charAt(i) > 64 && token.charAt(i) < 91
      || token.charAt(i) > 96 && token.charAt(i) < 123))
        return false;
      if(!(token.charAt(i) > 47 && token.charAt(i) < 58
      || token.charAt(i) > 64 && token.charAt(i) < 91
      || token.charAt(i) > 96 && token.charAt(i) < 123))
        return false;
    }
    if(token.equals("while")) return false;
    else if(token.equals("endwhile")) return false;
    else if(token.equals("if")) return false;
    else if(token.equals("endif")) return false;
    else if(token.equals("else")) return false;
    else if(token.equals("end")) return false;
    else if(token.equals("beginfunction")) return false;
    else if(token.equals("endfunction")) return false;
    else if(token.equals("start")) return false;
    else if(token.equals("return")) return false;
    else if(token.equals("true")) return false;
    else if(token.equals("false")) return false;
    else if(token.equals("break")) return false;
    else if(token.equals("pause")) return false;

    return true;
  }

  /**
   * Does
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isString(String token)
  {
    if(token.length() < 2) return false;
    if(token.charAt(0) != '"') return false;
    if(token.charAt(token.length() - 1) != '"') return false;
//    for(int i = 1 ; i < token.length() - 1 ; ++i)
//      if(!(token.charAt(i) > 64 && token.charAt(i) < 91
//      || token.charAt(i) > 96 && token.charAt(i) < 123))
//        return false;
    return true;
  }

  /**
   * Does
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isInt(String token)
  {
    if(token.length() == 0) return false;
    for(int i = 0 ; i < token.length() ; ++i)
    {
      if(!(token.charAt(i) > 47 && token.charAt(i) < 58 ))
        return false;
    }
    return true;
  }

  /**
   * Does
   * @param token is the token to be checked
   * @return a boolean depending on evaluation value
   */
  public static boolean isFloat(String token)
  {
    if(token.length() < 3) return false;
    int i;
    for(i = 0 ; i < token.length() && token.charAt(i) != 46 ; ++i)
    {
      if(!(token.charAt(i) > 47 && token.charAt(i) < 58 ))
        return false;
    }
    if(i == 0 || i >= token.length() - 1) return false;
    for(int j = i + 1 ; j < token.length() && token.charAt(j) != 46 ; ++j)
    {
      if(!(token.charAt(j) > 47 && token.charAt(j) < 58 ))
        return false;
    }
    return true;
  }


}


