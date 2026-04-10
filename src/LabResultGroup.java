

public class LabResultGroup {

    private String groupID;    
    private String groupName;   

    public LabResultGroup(String groupID, String groupName) {
        this.groupID   = groupID;
        this.groupName = groupName;
    }

    public String getGroupId() {
        return groupID;
    }

    public String getGroupName() {
        return groupName;
    }

    @Override
    public String toString() {
        return "LabResultGroup{" +
               "groupID='"   + groupID   + "'" +
               ", groupName='" + groupName + "'" +
               "}";
    }
}
