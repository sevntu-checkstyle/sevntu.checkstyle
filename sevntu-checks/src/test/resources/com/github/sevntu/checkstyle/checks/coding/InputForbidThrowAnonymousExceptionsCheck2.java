package com.github.sevntu.checkstyle.checks.coding;
public class InputForbidThrowAnonymousExceptionsCheck2 {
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
    
    
    public void anonEx2() {
        RuntimeException run = new RuntimeException() {};
        try {
            //some code
            double s = 3.14;
        } catch (Exception e) {
            throw run;
        }
    }
    
    public void notAnonEx3() {
        RuntimeException run = new RuntimeException();
        try {
            //some code
            Object re = null;
        } catch (Exception e) {
            throw run;
        }
    }
    
}
