import java.util.ArrayList;

public class Presenter {
    private int presenterId;
    private String fname, lname, title, bio;

    public Presenter(){
        this.presenterId = -1;
        this.fname = "";
        this.lname = "";
        this.title = "";
        this.bio = "";
    }

    public Presenter(int presenterId, String fname, String lname, String title, String bio){
        this.presenterId = presenterId;
        this.fname = fname;
        this.lname = lname;
        this.title = title;
        this.bio = bio;
    }

    public int getPresenterId() {
        return this.presenterId;
    }

    public void setPresenterId(int presenterId) {
        this.presenterId = presenterId;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public ArrayList<String> fetchPresenterNames(EventXdatabase db) {
        String query = "SELECT * FROM presenter";
        ArrayList<Presenter> presenters = db.getPresenterData(query);
        
        ArrayList<String> presenterNames = new ArrayList<>();
        for (Presenter presenter : presenters) {
            String fullName = presenter.getFname() + " " + presenter.getLname();
            presenterNames.add(fullName);
        }
        
        return presenterNames;
    }

    public int convertPresenterNameToId(EventXdatabase db, String fullName) {
        String query = "SELECT presenter_id FROM presenter WHERE presenter_fname = ? AND presenter_lname = ?";
        String[] names = fullName.split("\\s+");
        String firstName = names[0];
        String lastName = names[1];
        
        return db.getPresenterIdByFullName(query, firstName, lastName);
    }
    
}
