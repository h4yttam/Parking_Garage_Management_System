package observer;

/** 
*@author Laith Fararjeh
*/

public interface Subject {
    void addObserver(DataObserver observer);
    void removeObserver(DataObserver observer);
    void notifyObservers(String dataType);
}
