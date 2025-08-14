package PSCPM;

import java.io.*;
import java.util.*;

public class SpatialSocialWeightedDistance {
    private Map<String, String> Emap; //好友集
    private Map<String, Set<String>> userFeature; //用户特征集
    private double max_dist;
    private Map<String, Map<String, Double>> sp_distMap; //空间距离集
    private Map<String, Map<String, Double>> so_distMap; //社会距离集
    private Map<String, Map<String, Double>> sp_so_distMap; //社会-空间权重距离集
    private double om;
    private double ep;

    public SpatialSocialWeightedDistance(double om, double ep) {
        Emap = new HashMap<>();
        userFeature = new HashMap<>();
        sp_distMap = new HashMap<>();
        so_distMap = new HashMap<>();
        sp_so_distMap = new HashMap<>();
        this.om = om;
        this.ep = ep;
    }

    //计算实例间的空间距离
    //计算两个实例间的欧式距离
    private double cal_European_Distance(Ins ins1, Ins ins2) {
        double x2 = Math.pow((ins1.getLat() - ins2.getLat()), 2.0);
        double y2 = Math.pow((ins1.getLng() - ins2.getLng()), 2.0);
        double dist = Math.sqrt((x2 + y2));
        return dist;
    }

    //计算实例之间的距离
    //input的内容形式是“id feature lat lng users”
    private void cal_Spatial_Distance(String input) {
        Map<String, List<Ins>> map = new HashMap<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(input)));
            String line = null;
            while ((line = reader.readLine()) != null) {
                if (line.equals("")) {
                    continue;
                }
                String[] tmp = line.split("\t");
                String feature = tmp[1];
                String id = tmp[0];
                double lat = Double.parseDouble(tmp[2]);
                double lng = Double.parseDouble(tmp[3]);
                Ins Ins = new Ins(feature, id, lat, lng);
                if (!map.containsKey(feature)) {
                    map.put(feature, new ArrayList<>());
                }
                map.get(feature).add(Ins);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        List<String> fList = new ArrayList<>();
        fList.addAll(map.keySet()); //存储所有的特征集合
        Collections.sort(fList);

        max_dist = 0.0;
        for (int i = 0; i < fList.size(); i++) {
            List<Ins> insList1 = map.get(fList.get(i));
            for (int j = 0; j < fList.size(); j++) {
                List<Ins> insList2 = map.get(fList.get(j));
                for (Ins ins1 : insList1) {
                    for (Ins ins2 : insList2) {
                        double dist = Double.MAX_VALUE;
                        //平面坐标计算
                        if (!ins1.getInstance().equals(ins2.getInstance())) {
                            dist = cal_European_Distance(ins1, ins2);
                            //找出Maxdist
                            if (dist > max_dist) {
                                max_dist = dist;
                            }
//                                System.out.println(dist);
                            HashMap<String, Double> maptmp = new HashMap<String, Double>();
                            maptmp.put(ins2.getInstance(), dist);
                            sp_distMap.put(ins1.getInstance(), maptmp);
                        }
                    }
                }
            }
        }

        for (Map.Entry<String, Map<String, Double>> entry : sp_distMap.entrySet()) {
            String ins1 = entry.getKey();
            for (Map.Entry<String, Double> entry1 : entry.getValue().entrySet()) {
                String ins2 = entry1.getKey();
                double dist = entry1.getValue();
                double sp_dist = dist / max_dist;
                
                sp_distMap.get(ins1).put(ins2, sp_dist);
            }
        }
    }

    //计算实例间的社会距离
    //path的内容是“id feature lat lng users”
    //生成用户特征集
    private void gen_User_Feature_Map(String path) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(path)));
            String line = null;
            while ((line = reader.readLine()) != null) {
                if (line.equals("")) {
                    continue;
                }
                String[] tmp = line.split("\t");
                String feature = tmp[1];
                String id = tmp[0];
                double lat = Double.parseDouble(tmp[2]);
                double lng = Double.parseDouble(tmp[3]);
                String users = tmp[4];
                Ins Ins = new Ins(feature, id, lat, lng, users);

                String[] usertmp = users.split(",");
                for (int i = 0; i < usertmp.length; i++) {
                    String user = usertmp[i];

                    if (!userFeature.containsKey(user)) {
                        userFeature.put(user, new HashSet<>());
                    }
                    userFeature.get(user).add(feature);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //input的内容是“id feature lat lng users”
    private void cal_Social_Distance(String input) {
        Map<String, List<Ins>> map = new HashMap<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(input)));
            String line = null;
            while ((line = reader.readLine()) != null) {
                if (line.equals("")) {
                    continue;
                }
                String[] tmp = line.split("\t");
                String feature = tmp[1];
                String id = tmp[0];
                double lat = Double.parseDouble(tmp[2]);
                double lng = Double.parseDouble(tmp[3]);
                String users = tmp[4];
                Ins Ins = new Ins(feature, id, lat, lng, users);
                if (!map.containsKey(feature)) {
                    map.put(feature, new ArrayList<>());
                }
                map.get(feature).add(Ins);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        List<String> fList = new ArrayList<>();
        fList.addAll(map.keySet()); //存储所有的特征集合
        Collections.sort(fList);

        gen_User_Feature_Map(input);
        double eta= 1 / 2 * userFeature.size(); //相似性阈值
        for (int i = 0; i < fList.size(); i++) {
            List<Ins> insList1 = map.get(fList.get(i));
            for (int j = 0; j < fList.size(); j++) {
                List<Ins> insList2 = map.get(fList.get(j));
                for (Ins ins1 : insList1) {
                    for (Ins ins2 : insList2) {
                        double so_dist = Double.MAX_VALUE;
                        //实例间的社会距离计算
                        if (!ins1.getInstance().equals(ins2.getInstance())) {
                            Set<String> US = computeSimilarVisitingUsers(ins1, ins2, eta);
                            String[] user1tmp = ins1.getUsers().split(",");
                            String[] user2tmp = ins2.getUsers().split(",");
                            HashSet<String> usersSet = new HashSet<>();
                            for (int k = 0; k < user1tmp.length; k++) {
                                usersSet.add(user1tmp[k]);
                            }
                            for (int k = 0; k < user2tmp.length; k++) {
                                usersSet.add(user2tmp[k]);
                            }
                            so_dist = 1 - (US.size() / usersSet.size());

                            HashMap<String, Double> maptmp = new HashMap<>();
                            maptmp.put(ins2.getInstance(), so_dist);
                            so_distMap.put(ins1.getInstance() , maptmp);
                        }
                    }
                }
            }
        }
    }

    private Set<String> computeSimilarVisitingUsers(Ins ins1, Ins ins2, double eta) {
        String[] u1 = ins1.getUsers().split(",");
        String[] u2 = ins2.getUsers().split(",");
        Set<String> SU = new HashSet<>();
        for (int a = 0; a < u1.length; a++) {
            for (int b = 0; b < u2.length; b++) {
                if (u1[a].equals(u2[b])) {
                    SU.add(u1[a]);
                } else if (Emap.get(u1[a]).contains(u2[b])) {
                    SU.add(u1[a]);
                } else if (VFS(u1[a], u2[b]) <= eta) {
                    SU.add(u1[a]);
                }
            }
        }

        for (int b = 0; b < u1.length; b++) {
            for (int a = 0; a < u2.length; a++) {
                if (u1[b].equals(u2[a])) {
                    SU.add(u1[b]);
                } else if (Emap.get(u1[b]).contains(u2[a])) {
                    SU.add(u1[b]);
                } else if (VFS(u1[b], u2[a]) <= eta) {
                    SU.add(u1[b]);
                }
            }
        }
        return SU;
    }

    private double VFS(String ua, String ub) {
        double VFS = Double.MAX_VALUE;
        Set<String> u1feature = userFeature.get(ua);
        Set<String> u2feature = userFeature.get(ub);
        HashSet<String> retainSet = new HashSet<>();
        retainSet.addAll(u1feature);
        retainSet.retainAll(u2feature); //u1feature和u2feature的交集
        HashSet<String> allSet = new HashSet<>();
        allSet.addAll(u1feature);
        allSet.addAll(u2feature);
        VFS = 1 - (retainSet.size() / allSet.size());
        return VFS;
    }

    //计算社会-空间权重距离
    private void cal_Spatial_Social_Weighted_Distance(String output){
        for (Map.Entry<String, Map<String, Double>> entry1 : sp_distMap.entrySet()){
            String ins1 = entry1.getKey();
            for (Map.Entry<String, Double> entry2 : entry1.getValue().entrySet()){
                String ins2 = entry2.getKey();
                if (so_distMap.containsKey(ins1)){
                    if (so_distMap.get(ins1).containsKey(ins2)){
                        double sp_dist = sp_distMap.get(ins1).get(ins2);
                        double so_dist = so_distMap.get(ins1).get(ins2);
                        double sp_so_dist = om * sp_dist + (1 - om) * so_dist;
                        if (sp_so_dist <= ep){
                            Map<String, Double> maptmp = new HashMap<>();
                            maptmp.put(ins2, sp_so_dist);
                            sp_so_distMap.put(ins1, maptmp);
                        }
                    } else {
                        continue;
                    }
                }
                else if (so_distMap.containsKey(ins2)){
                    if (so_distMap.get(ins2).containsKey(ins1)){
                        double sp_dist = sp_distMap.get(ins2).get(ins1);
                        double so_dist = so_distMap.get(ins2).get(ins1);
                        double sp_so_dist = om * sp_dist + (1 - om) * so_dist;
                        if (sp_so_dist <= ep){
                            Map<String, Double> maptmp = new HashMap<>();
                            maptmp.put(ins1, sp_so_dist);
                            sp_so_distMap.put(ins2, maptmp);
                        }
                    } else {
                        continue;
                    }
                }
            }
        }

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(new File(output)));
            for (Map.Entry<String, Map<String, Double>> entry1 : sp_so_distMap.entrySet()){
                String ins1 = entry1.getKey();
                for (Map.Entry<String, Double> entry2 : entry1.getValue().entrySet()){
                    String ins2 = entry2.getKey();
                    writer.write(ins1 + "," + ins2 + "," + entry2.getValue());
                    writer.newLine();
                }
            }
            writer.flush();
            writer.close();
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        double om = 0.5;
        double ep = 0.5;
        String input = ""; //内容形式为“id feature lat lng users”
        String output = ""; //内容形式为”ins1，ins2，sp_so_dist“
        SpatialSocialWeightedDistance SpatialSocialWeightedDistance = new SpatialSocialWeightedDistance(om, ep);
        SpatialSocialWeightedDistance.cal_Spatial_Distance(input);
        SpatialSocialWeightedDistance.cal_Social_Distance(input);
        SpatialSocialWeightedDistance.cal_Spatial_Social_Weighted_Distance(output);
    }
}
