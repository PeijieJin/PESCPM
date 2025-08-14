package PSCPM;

public class Ins {
    private double lat; //纬度
    private double lng; //经度
    private String feature; //特征
    private String id; //实例的编号
    private String users; //实例的效用

    public Ins(String feature, String id, double lat, double lng){
        this.feature = feature;
        this.id = id;
        this.lat = lat;
        this.lng = lng;
    }
    public Ins(String feature, String id, double lat, double lng, String users){
        this.feature = feature;
        this.id = id;
        this.users = users;
        this.lat = lat;
        this.lng = lng;
    }

    public void setUsers(String users) {
        this.users = users;
    }

    public String getUsers() {
        return users;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public String getFeature() {
        return feature;
    }

    public String getId() {
        return id;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInstance(){
        return getFeature() + "." + getId();
    }

}
