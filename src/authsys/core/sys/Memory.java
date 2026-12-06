package authsys.core.sys;

import authsys.core.types.Type;
import java.util.HashMap;

/**
 * Maintains the memory state for the Authoring System 2002.
 * @author Russell Louks, Blake Stearman
 * @version 1.0
 */
public class Memory
{
  /** Maps each type with it's memory address in a HashMap. */  
  private HashMap _mem = null;
  
  /** The address counter insures that each type receives a unique memory address. */
  private int     _addrCounter;
  
  /** Creates new Memory */
  public Memory()
  {
    _mem = new HashMap();
    _addrCounter = 0;
  }
  
  /**
   * Allocates a unique memory address to the Type and stores a reference
   * to the type within the memory HashMap.
   * @param t the Type to store a reference for.
   * @return a the address assigned to the Type.
   */  
  public int alloc(Type t)
  {
    _mem.put(""+_addrCounter, t);
    return _addrCounter++;
  }
  
  /**
   * Removes the reference to the Type at the specified address.
   * @param addr the address to free.
   */  
  public void free(int addr)
  {
    _mem.remove(""+addr);
  }
  
  /**
   * Gets the reference to the Type at the specified address.
   * @param addr the address of the Type being sought.
   * @return Type the type at the specified addres. 
   */  
  public Type getTypeFromAddr(int addr)
  {
    return (Type)_mem.get(""+addr);
  }
  
  /** Clears memory and resets the address counter. */  
  public void clearMemory()
  {
    _mem.clear();
    _addrCounter = 0;
  }
  
}