package com.github.sevntu.checkstyle.checks.coding;
public class InputForbidThrowAnonymousExceptionsCheck {
	public void anonymousEx() {
		int k = 4; try {
			//some code
		    k = 4;
		} catch (Exception e) {
		      throw new RuntimeException("k: " + k) { //anonymous exception declaration
		           //some code
		      };
		 } 
	}
	
	public void notAnonEx() {
		Object o = null; try {
			//some code
		    o = null;
		} catch (Exception e) {
			throw new RuntimeException("o: " + o);
		}
	}
	
	public void notAnonEx3() {
        RuntimeException re = new RuntimeException();
        try {
            //some code
            String rse = "lol";
        } catch (Exception e) {
            throw re;
        }
    }
	
}
