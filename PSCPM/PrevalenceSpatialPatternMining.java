package PSCPM;

import com.sun.deploy.pings.Pings;

import java.io.*;
import java.util.*;

public class PrevalenceSpatialPatternMining {
    private Map<String, Map<String, List<String>>> adjacentInstance; //相邻实例列表
    private Map<String, Set<String>> adjacentFeature; //相邻特征集
    private Map<String, Map<String, Set<String>>> starNeighbor; // 存放每个实例的邻居
    private Map<String, Integer> fMap; //存储每个特征的实例数
    private Map<String, List<String>> fInstance; //存储每特征的实例
    private Map<String, Map<String, Double>> NeighborsDistances;//存放邻近距离
    private List<String> path;
    private Set<Set<String>> res;
    private List<String> path1;
    private List<List<String>> res1;
    private Map<String, Set<String>> PIns;
    private Map<String, Map<String, Double>> Fractions;//存放每个实例得到的fraction
    //    private double ep;
//    private double om;
    private double gam;
    private double min_spi;
    private int maxInsNum; //记录最大实例数
    private double gam1; //从实例层面出发来设定γ值
    private double gam2; //从特征层面出发来设定γ值
    private double minspi;
    private double maxspi;
    private double sumspi;
    private double sumcount;


    public PrevalenceSpatialPatternMining(double gam, double min_spi) {
        this.minspi = Double.MAX_VALUE;
        this.maxspi = 0;
        this.sumcount = 0;
        this.sumspi = 0;
        this.gam = gam;
        this.min_spi = min_spi; //最小空间参与度阈值
        fMap = new HashMap<>();
        fInstance = new HashMap<>();
        adjacentFeature = new TreeMap<>();
        adjacentInstance = new TreeMap<>();
        starNeighbor = new HashMap<>();
        NeighborsDistances  = new HashMap<>();
        Fractions = new HashMap<>();
    }

    //读取数据，统计每个特征的实例数目
    //path的内容是“id feature lat lng”
    private void readInstance(String path) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(path)));
            String line = null;
//            int count = 0;

            while ((line = reader.readLine()) != null) {
                if (line.equals("")) { //如果字符串为空，继续读取下一行
                    continue;
                }

//                count++;
                String[] tmp = line.split("\t");
                String feature = tmp[0];
                String id = tmp[1];
                String ins = feature + "." + id;

                if (!fInstance.containsKey(feature)) {
                    fInstance.put(feature, new ArrayList<>());
                }
                fInstance.get(feature).add(ins);

                if (!fMap.containsKey(feature)) {
                    fMap.put(feature, 0);
                }
                fMap.put(feature, fMap.get(feature) + 1);
            }
//            System.out.println(fMap.size());
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void calculateMaxInsNumber() {
        maxInsNum = 0;
        for (Map.Entry<String, List<String>> entry : fInstance.entrySet()) {
            int count = entry.getValue().size();
            if (count > maxInsNum) {
                maxInsNum = count;
            }
        }
    }

    //生成相邻实例集和相邻特征集
    //path的内容形式是“ins1，ins2，sp_dist”
    private Map<String, Double> readNeighbor(String path) {
        Map<String, Double> preMap = new HashMap<>(); //统计二阶模式(模式，最小参与度)
        Map<String, List<String>> tables = new HashMap<>(); //存放(二阶模式，表实例)
//        int count = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(path)));
            String line = null;

            while ((line = reader.readLine()) != null) {
                if (line.equals("")) { //如果字符串为空，继续读取下一行
                    continue;
                }

//                count++;
                String[] tmp = line.split(",");
                Double dist = Double.parseDouble(tmp[2]);

//                double num = ep / om;
//                if (sp_so_dist <= num) {
                String ins1 = tmp[0]; //第一个特征.实例
                int index1 = ins1.indexOf(".");
                String f1 = ins1.substring(0, index1); //第一个特征
                int num1 = fMap.get(f1);
                String id1 = ins1.substring(index1 + 1); //第一个特征的实例
                String ins2 = tmp[1]; //第二个特征.实例
                int index2 = ins2.indexOf(".");
                String f2 = ins2.substring(0, index2); //第二个特征
                int num2 = fMap.get(f2);
                String id2 = ins2.substring(index2 + 1); //第二个特征的实例


                //存ins1的相邻实例 e.g.<A.1,<B,<B.1,B.2,...>>>
                if (!f1.equals(f2)) {
                    if (!adjacentInstance.containsKey(ins1)) {
                        adjacentInstance.put(ins1, new TreeMap<>());
                    }
                    if (!adjacentInstance.get(ins1).containsKey(f2)) {
                        adjacentInstance.get(ins1).put(f2, new ArrayList<>());
                    }
                    adjacentInstance.get(ins1).get(f2).add(ins2);

                    //存ins2的相邻实例
                    if (!adjacentInstance.containsKey(ins2)) {
                        adjacentInstance.put(ins2, new TreeMap<>());
                    }
                    if (!adjacentInstance.get(ins2).containsKey(f2)) {
                        adjacentInstance.get(ins2).put(f1, new ArrayList<>());
                    }
                    adjacentInstance.get(ins2).get(f1).add(ins1);

                    //存ins1的相邻特征 e.g.<A.1,<B,C,D,...>>
                    if (!adjacentFeature.containsKey(ins1)) {
                        adjacentFeature.put(ins1, new TreeSet<>());
                    }
                    adjacentFeature.get(ins1).add(f2);

                    //存ins2的相邻特征
                    if (!adjacentFeature.containsKey(ins2)) {
                        adjacentFeature.put(ins2, new TreeSet<>());
                    }
                    adjacentFeature.get(ins2).add(f1);

                    //记录邻近距离
                    if (!NeighborsDistances.containsKey(ins1)) {
                        NeighborsDistances.put(ins1,
                                new HashMap<String, Double>());
                        NeighborsDistances.get(ins1).put(ins2, dist);
                    }
                    if (!NeighborsDistances.get(ins1).containsKey(ins2)) {
                        double b = 0;
                        NeighborsDistances.get(ins1)
                                .put(ins2, dist);
                    }

                    if (!NeighborsDistances.containsKey(ins2)) {
                        NeighborsDistances.put(ins2,
                                new HashMap<String, Double>());
                        NeighborsDistances.get(ins2).put(ins1, dist);
                    }
                    if (!NeighborsDistances.get(ins2).containsKey(ins1)) {

                        NeighborsDistances.get(ins2)
                                .put(ins1, dist);
                    }

                    //生成2阶候选模式
//                    String pattern = null;
//                    String row = null;
//                    if (f1.compareTo(f2) < 0) { //f1比f2小
//                        pattern = f1 + "," + f2;
//                        row = ins1 + "," + ins2;
//                    } else { //f1比f2大
//                        pattern = f2 + "," + f1;
//                        row = ins2 + "," + ins1;
//                    }
//                    if (!tables.containsKey(pattern)) {
//                        tables.put(pattern, new ArrayList<>());
//                    }
//                    tables.get(pattern).add(row);

                    if (num1 < num2) {
                        if (!starNeighbor.containsKey(f1)) {
                            starNeighbor.put(f1,
                                    new HashMap<String, Set<String>>());
                        }
                        if (!starNeighbor.get(f1).containsKey(id1)) {
                            starNeighbor.get(f1)
                                    .put(id1, new HashSet<String>());
                        }
                        starNeighbor.get(f1).get(id1).add(ins2);

                        String item = f1 + "," + f2;
                        if (!tables.containsKey(item)) {
                            tables.put(item, new ArrayList<String>());
                        }
                        String rowIns = id1 + "," + id2;
                        tables.get(item).add(rowIns);
                    } else if (num1 == num2) {
                        if (f1.compareTo(f2) < 0) {
                            if (!starNeighbor.containsKey(f1)) {
                                starNeighbor.put(f1,
                                        new HashMap<String, Set<String>>());
                            }
                            if (!starNeighbor.get(f1).containsKey(id1)) {
                                starNeighbor.get(f1).put(id1,
                                        new HashSet<String>());
                            }
                            starNeighbor.get(f1).get(id1).add(ins2);
                            String item = f1 + "," + f2;
                            if (!tables.containsKey(item)) {
                                tables.put(item, new ArrayList<String>());
                            }
                            String rowIns = id1 + "," + id2;
                            tables.get(item).add(rowIns);
                        } else {
                            if (!starNeighbor.containsKey(f2)) {
                                starNeighbor.put(f2,
                                        new HashMap<String, Set<String>>());
                            }
                            if (!starNeighbor.get(f2).containsKey(id2)) {
                                starNeighbor.get(f2).put(id2,
                                        new HashSet<String>());
                            }
                            starNeighbor.get(f2).get(id2).add(ins1);

                            String item = f2 + "," + f1;
                            if (!tables.containsKey(item)) {
                                tables.put(item, new ArrayList<String>());
                            }
                            String rowIns = id2 + "," + id1;
                            tables.get(item).add(rowIns);
                        }
                    } else {
                        if (!starNeighbor.containsKey(f2)) {
                            starNeighbor.put(f2,
                                    new HashMap<String, Set<String>>());
                        }
                        if (!starNeighbor.get(f2).containsKey(id2)) {
                            starNeighbor.get(f2)
                                    .put(id2, new HashSet<String>());
                        }
                        starNeighbor.get(f2).get(id2).add(ins1);

                        String item = f2 + "," + f1;
                        if (!tables.containsKey(item)) {
                            tables.put(item, new ArrayList<String>());
                        }
                        String rowIns = id2 + "," + id1;
                        tables.get(item).add(rowIns);
                    }
                }

//                }
            }
//            System.out.println(count);
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        FractionComputation();
//        //生成二阶候选空间并置模式
//        for (Map.Entry<String, List<String>> entry : tables.entrySet()) {
//            double SPI = SupportComputation(entry.getKey());
//            if (SPI == 0) {
//                continue;
//            }
//            this.sumspi = this.sumspi + SPI;
//            this.sumcount = this.sumcount + 1;
//
//            if (this.minspi > SPI) {
//                this.minspi = SPI;
//            }
//            if (this.maxspi < SPI) {
//                this.maxspi = SPI;
//            }
//            preMap.put(entry.getKey(), SPI);
//        }

        return preMap;
    }

    // 生成二阶模式的候选
    private Set<String> gen_candidate_sizeTwo_colocation() {
        Set<String> candidateSet = new HashSet<String>();
        List<String> list = new ArrayList<>();
        list.addAll(fInstance.keySet());
        Collections.sort(list);
        for (int i = 0; i < list.size(); i++) {
            String f1 = list.get(i);
            for (int j = i + 1; j < list.size(); j++) {
                String f2 = list.get(j);
                String candidate = f1 + "," + f2;
                candidateSet.add(candidate);
            }
        }
        return candidateSet;
    }

    /*
     * FractionComputation
     */
    public double FractionComputation() {
        double lable = 0;
        for (Map.Entry<String, Map<String, List<String>>> neigh : adjacentInstance.entrySet()) {
            int index = neigh.getKey().indexOf(".");
            String f1 = neigh.getKey().substring(0, index);
            for (Map.Entry<String, List<String>> tem : neigh.getValue().entrySet()) {
                if (!Fractions.containsKey(neigh.getKey())) {
                    Fractions.put(neigh.getKey(), new HashMap<String, Double>());
                }
                if (Fractions.get(neigh.getKey()).containsKey(tem.getKey())) {
                    Fractions.get(neigh.getKey()).put(tem.getKey(), 0.0);
                }
                double neighs = 0;
                for (String str : tem.getValue()) {
                    if (adjacentInstance.containsKey(str)) {

                        double num = adjacentInstance.get(str).get(f1).size();
                        neighs = neighs + (1 / num);
                    }
                }

                if (neighs >= 1) neighs = 1;
                lable = neighs;
                Fractions.get(neigh.getKey()).put(tem.getKey(), neighs);
            }

        }
        return lable;
    }

    //从相邻实例的平均数量层面出发，设置gam1
    private void computeInstanceGamma() {
        int sum1 = 0;
        int sum2 = 0;
        Set<String> fSet = new HashSet<>(fMap.keySet());
        for (String f : fSet) {
            if (!fInstance.containsKey(f)) {
                continue;
            }

            Set<String> insSet = new HashSet<>(fInstance.get(f));
            for (String ins : insSet) {
                if (!adjacentInstance.containsKey(ins)) {
                    continue;
                }
                int index = ins.lastIndexOf(".");
                String ftmp = ins.substring(0, index - 1);
                for (String f1 : fSet) {
                    if (f1.equals(ftmp)) {
                        continue;
                    }
                    if (!adjacentInstance.get(ins).containsKey(f1)) {
                        continue;
                    }
                    sum1 += adjacentInstance.get(ins).get(f1).size();
                }
            }

            sum2 += fMap.get(f);
        }

        double AVGAI = Double.valueOf(sum1) / Double.valueOf(sum2);
        double AVGI = Double.valueOf(sum2) / fSet.size();
        gam1 = AVGAI / AVGI;
        if (gam1 < 0.5) {
            gam1 = 0.5;
        }
        if (gam1 > 1) {
            gam1 = 1;
        }
    }

    //从相邻特征的平均数量层面出发，设置gam2
    private void computeFeatureGamma() {
        int sum1 = 0;
        int sum2 = 0;
        Set<String> fSet = new HashSet<>(fMap.keySet());
        for (String f : fSet) {
            if (!fInstance.containsKey(f)) {
                continue;
            }

            Set<String> insSet = new HashSet<>(fInstance.get(f));
            for (String ins : insSet) {
                if (!adjacentFeature.containsKey(ins)) {
                    continue;
                }
                sum1 += adjacentFeature.get(ins).size();
            }

            sum2 += fMap.get(f);
        }

        double AVFAF = Double.valueOf(sum1) / sum2;
        gam2 = AVFAF / fSet.size();
        if (gam2 < 0.5) {
            gam2 = 0.5;
        }
        if (gam2 > 1) {
            gam2 = 1;
        }
    }

    //支持测量空间并置模式
    private double SupportComputation(String pattern) {
        double SPI = Double.MAX_VALUE;
        String[] featuretmp = pattern.split(",");
        PIns = new HashMap<>();
        PIns.putAll(Filter_3(pattern));
        Set<String> cp = new HashSet<>();
//        System.out.println("cp:"+pattern);
        for (int i = 0; i < featuretmp.length; i++) {
            cp.add(featuretmp[i]);
        }
        for (int i = 0; i < featuretmp.length; i++) {
            String f = featuretmp[i];
//            ArrayList<String> insList = new ArrayList<>();
//            if (fInstance.get(f) == null){
//                System.out.println(f);
//            }
//            insList.addAll(fInstance.get(f));
            List<String> insList = new ArrayList<>();
            insList.addAll(PIns.get(f));
            for (int j = 0; j < insList.size(); j++) {
                String ins = insList.get(j);

                //给定一个并置模式cp={f_1,f_2,...,f_k}和一个实例i_j(i_j.f∊cp),如果|AF(i_j)⋂cp|<⌈γ⋅(k-1)⌉,i_j一定不包含在PIns(i_j.f,cp)中
                if (!adjacentFeature.containsKey(ins)) {
                    continue;
                }
                Set<String> intersectionSet = new HashSet<>(adjacentFeature.get(ins)); //取出实例i_j的所有邻近特征
                intersectionSet.retainAll(cp);
                int size1 = intersectionSet.size();
                int size2 = (int) Math.ceil(gam * (cp.size() - 1));
                if (size1 < size2) {
                    PIns.get(f).remove(ins);
                    continue;
                }

                if (Combinatorial_Search(ins, cp) == true) {
                    continue;
                }
            }

            //如果模式cp中任一特征没有参与实例，则该模式不可能成为频繁模式
            if (PIns.get(f) == null) {
//                System.out.println("0");
                return 0;
            }
            // System.out.println("参与实例2："+PIns.toString());
        }
//        System.out.println("参与实例1："+PIns.toString());
        //计算支持度
        for (Map.Entry<String, Set<String>> entry : PIns.entrySet()) {
            double SPR = 0;
            for (String o : entry.getValue()) {
                if (Filter_4(pattern, o) == true) {
                    //  System.out.println("2222222"+f+"参与实例："+PIns.get(f));
                    //  System.out.println("参与实例3："+PIns.toString());
//                    SPR = computeParticipationRatio(entry.getKey(), cp);

                    /*
                    FS
                    */
                    SPR = SPR + FractionAggregation(pattern, o);
                }
            }

//            System.out.println(f+"spr:"+SPR);
            SPR = SPR / fMap.get(entry.getKey());
            if (SPR < SPI) { //SPI = min{SPR}
//                System.out.println("1");
//                System.out.println("SPR:" + SPR);
                //  System.out.println(SPR);
                SPI = SPR; //归一化[0,1]
            }

        }
//        System.out.println(SPI);
//        SPI=SPI/100;
//        System.out.println(SPI);
        return SPI;
    }

    /*
     * FractionAggregation
     */
    public double FractionAggregation(String item, String o) {
        double FA = 0;
        String[] tem = item.split(",");
        double min = Double.MAX_VALUE;
        int index = o.indexOf(".");
        String f = o.substring(0, index);
        if (Fractions.containsKey(o)) {
            for (int i = 0; i < tem.length; i++) {
                if (!f.equals(tem[i])) {
                    if (Fractions.get(o).containsKey(tem[i])) {
                        if (Fractions.get(o).get(tem[i]) < min) {
                            min = Fractions.get(o).get(tem[i]);
                        }
                    }

                }


            }
        }
        FA = min;

        return FA;
    }

    //过滤部分
    public Map<String, Set<String>> Filter_3(String item)//先把可能参到团中的实例过滤一遍
    {
        Map<String, Set<String>> ins = new HashMap<>();

        String[] tem = item.split(",");
        for (int i = 0; i < tem.length; i++) {
            Set<String> insi = new HashSet<>();
            Set<String> insi1 = new HashSet<>();
            insi.addAll(fInstance.get(tem[i]));
            insi1.addAll(fInstance.get(tem[i]));

            for (String str : insi) {
                int ii= str.indexOf(".");
                String f1 = str.substring(0, ii);
                if (adjacentInstance.containsKey(str)) {
                    for (int j = 0; j < tem.length; j++) {

                        if (!tem[j].equals(f1) && !adjacentInstance.get(str).containsKey(tem[j])) {
                            insi1.remove(str);
                        }
                    }
                } else {
                    insi1.remove(str);
                }
            }
            if (!ins.containsKey(tem[i])) {
                ins.put(tem[i], new HashSet<>());
            }
            ins.put(tem[i], insi1);
        }

        return ins;
    }

    public boolean Filter_4(String item, String o)//查询时候存在一个团
    {
        Map<String, List<String>> neigh = new HashMap<>();
        List<List<String>> invertedlist = new ArrayList<List<String>>();
        int index = o.indexOf(".");
        String f1 = o.substring(0, index);
        String[] tem = item.split(",");
        List<String> fk = new ArrayList<String>();
        for (int i = 0; i < tem.length; i++) {
            if (!tem[i].equals(f1)) {
                fk.add(tem[i]);
            }
        }
        if (tem.length == 2) {
            if (adjacentInstance.containsKey(o) && adjacentInstance.get(o).containsKey(fk.get(0))) {
                return true;
            }

        } else {
            if (adjacentInstance.containsKey(o)) {
                int iterateSize = 1;
                for (int i = 0; i < tem.length; i++) {
                    if (!tem[i].equals(f1)) {
                        List<String> neighbors = new ArrayList<String>();
                        if (adjacentInstance.get(o).containsKey(tem[i])) {
                            neighbors.addAll(adjacentInstance.get(o).get(tem[i]));
                            Collections.sort(neighbors);
                            neigh.put(tem[i], neighbors);
                            invertedlist.add(neighbors);
                            iterateSize = iterateSize * neighbors.size();
                        } else {
                            return false;
                        }

                    }

                }
                int median = 1;    // 当前元素与左边已定元素的组合种数
                Map<Integer, int[]> indexMap = new HashMap<Integer, int[]>();
                for (int i = 0; i < invertedlist.size(); i++) {
                    median *= invertedlist.get(i).size();
                    int[] s = new int[2];
                    s[0] = 0; /* 每组元素的元素索引位置 */
                    s[1] = iterateSize / median;/*** 每组元素更换频率，即迭代多少次换下一个元素 */
                    indexMap.put(i, s);
                }
                int i = 1;    // 组合编号
                while (i <= iterateSize) {
                    String s = "";
                    // m值可变
                    List<String> clique1 = new ArrayList<String>();
                    clique1.add(o);
                    for (int m = 0; m < invertedlist.size(); m++) {
                        int[] num = indexMap.get(m);
                        int whenChg = num[1];    // 组元素更换频率
                        int index1 = num[0];        // 组元素索引位置
                        s = s + invertedlist.get(m).get(index1);
                        clique1.add(invertedlist.get(m).get(index1));
                        if (i % whenChg == 0) {
                            index1++;
                            // 该组中的元素组合完了，按照元素索引顺序重新取出再组合
                            if (index1 >= invertedlist.get(m).size()) {
                                index1 = 0;
                            }

                            indexMap.get(m)[0] = index1;
                        }
                    }
                    Collections.sort(clique1);
                    // System.out.println(clique1);
                    if (checkingRowinstance(clique1) == true) return true;
                    i++;
                }
            }


        }

        return false;
    }

    /*
     * 判断是否成团
     */
    public boolean checkingRowinstance(List<String> clique) {
        double max = 0;
        for (int i = 0; i < clique.size(); i++) {
            for (int j = i + 1; j < clique.size(); j++) {
                if (!NeighborsDistances.containsKey(clique.get(i))) {
                    return false;
                } else {
                    if (!NeighborsDistances.get(clique.get(i)).containsKey(clique.get(j))) return false;
                }
            }
        }
        return true;
    }

    private double computeParticipationRatio(String feature, Set<String> cp) {
        double SPR = 0;
        Set<String> insSet = new HashSet<>();
        //  System.out.println("------------------------------------------");
        //  System.out.println(feature+":");
        //    System.out.println("参与实例2："+PIns.toString());
        //  System.out.println("*****"+PIns.get(feature));

        insSet.addAll(PIns.get(feature));
//        System.out.println("参与实例4："+PIns.toString());
//        System.out.println("22222222222222222");
        //    System.out.println("参与实例个数："+insSet.size());
        for (String ins : insSet) {
//            System.out.println("---------");
//            System.out.println(SPR);
            SPR += computeRIC(ins, cp);
        }
//        System.out.println(SPR);
//        System.out.println("参与实例5："+PIns.toString());
        return SPR;
    }

    private double computeRIC(String ins, Set<String> cp) {
        double RIC = Double.MAX_VALUE;
        Set<String> newcp = new HashSet<>();
        newcp.addAll(cp);
        int index = ins.lastIndexOf(".");
        String f = ins.substring(0, index);
        newcp.remove(f);
        for (String f1 : newcp) {
            double RIF = 1;
            if (adjacentInstance.get(ins).containsKey(f1)) {
                List<String> AIlist = adjacentInstance.get(ins).get(f1);
                Set<String> set2 = new HashSet<>(PIns.get(f1));
                set2.retainAll(AIlist);

                if (!set2.isEmpty()) {

                    RIF = computeRIF(ins, f1);
                }
            }
            if (RIF < RIC) {
                RIC = RIF;
            }
        }
        return RIC;
    }

    private double computeRIF(String ins, String f1) {
        double RIF = 1;
        Set<String> insSet1 = new HashSet<>(PIns.get(f1));
        if (adjacentInstance.get(ins).containsKey(f1)) {
            RIF = 0;
            List<String> tmplist = adjacentInstance.get(ins).get(f1);
            Set<String> insSet2 = new HashSet<>();
//        System.out.println(tmplist.toString());
//            System.out.println(tmplist.size());
            insSet2.addAll(tmplist);
//        System.out.println(insSet2);
            insSet1.retainAll(insSet2);
            //   System.out.println(insSet1.size());
            for (String ins1 : insSet1) {
                RIF += computeRII(ins, ins1);
                if (RIF >= 1) {
                    RIF = 1;
                    break;
                }
            }
//            System.out.println(RIF);
        }
        return RIF;
    }

    private double computeRII(String ins1, String ins2) {
        double RII = 1;
        int index = ins1.lastIndexOf(".");
        String f1 = ins1.substring(0, index);
        Set<String> insSet1 = new HashSet<>(PIns.get(f1));
        if (adjacentInstance.get(ins2).containsKey(f1)) {
            List<String> tmplist = adjacentInstance.get(ins2).get(f1);
            Set<String> insSet2 = new HashSet<>();
            insSet2.addAll(tmplist);
            insSet1.retainAll(insSet2);
            if (!insSet1.isEmpty()) {
//                System.out.println(insSet1.size());
                RII = 1.0 / insSet1.size();
//                System.out.println(RII);
            }
        }

        return RII;
    }

    private boolean Combinatorial_Search(String ins, Set<String> cp) {
        int index = ins.lastIndexOf(".");
        String f1 = ins.substring(0, index);

        path1 = new ArrayList<>();
        res1 = new ArrayList<>();

        //构建实例i_j的搜索空间
        List<List<String>> S = new ArrayList<>();
        int k = cp.size();
        double num = 0;
        if (k >= 2) {
            num = (k - 2) / (k - 1);
        }
        if (1.0 >= gam && gam >= num) {
            for (String f2 : cp) {
                if (!f2.equals(f1)) {
//                    Map<String, List<String>> stringListMap = adjacentInstance.get(ins);
//                    boolean b = stringListMap.containsKey(f2);
//                    System.out.println(b);
                    if (adjacentInstance.get(ins).containsKey(f2)) {
                        List<String> listtmp = adjacentInstance.get(ins).get(f2);
                        S.add(listtmp);
                        //  System.out.println(S);
                    }
                }
            }


//            String[][] strings = new String[S.size()][];
//            int count = 0;
//            for (List<String> list : S) {
//                System.out.println(list.toString());
//                String[] tmp = list.toArray(new String[0]);
//                strings[count++] = tmp;
//            }
//            System.out.println(strings.toString());

            if (!S.isEmpty()) {
                String[][] strings = S.stream().map(x -> x.toArray(new String[0])).toArray(String[][]::new);

                getSubset1(strings, 0); //生成搜索空间中不同特征实例的全部组合
            }

            if (isClique(res1)) {
                return true;
            }
        } else if (num >= gam && gam >= 0.5) {
            Set<String> intersectionFeature = adjacentFeature.get(ins);
            intersectionFeature.retainAll(cp);
            for (String f2 : intersectionFeature) {
                List<String> listtmp1 = adjacentInstance.get(ins).get(f2);
                List<String> listtmp2 = new ArrayList<>();
                for (int i = 0; i < listtmp1.size(); i++) {
                    String ins1 = listtmp1.get(i);

                    //求差集cp-AF(i_j)-{i_j.f}
                    Set<String> set = adjacentFeature.get(ins);
                    Set<String> differenceSet = new HashSet<>(cp);
                    differenceSet.removeAll(set);
                    differenceSet.remove(f1);
                    for (String f3 : differenceSet) {
                        listtmp2.addAll(adjacentInstance.get(ins1).get(f3));
                    }
                }
                listtmp1.addAll(listtmp2);
                S.add(listtmp1);
            }

            if (!S.isEmpty()) {
                String[][] strings = S.stream().map(x -> x.toArray(new String[0])).toArray(String[][]::new);

                getSubset1(strings, 0); //生成搜索空间中不同特征实例的全部组合
            }


            int edgenum = (int) Math.ceil(gam * (k - 1));
            if (isyQuasiClique(edgenum, ins, cp, res1)) {
                return true;
            }
        }
        return false;
    }

//            String[][] a = new String[object.size()][];
//            for (List<String> list : object) {
//                String[] strings = list.toArray(new String[0]);
//            }
//            String[][] strings = object.stream().map(x -> x.toArray(new String[0])).toArray(String[][]::new);
//
//            getSubset(strings,0);

    private void getSubset1(String[][] s, int index) {
        if (index == s.length) {
            res1.add(new ArrayList<>(path1));
            return;
        }
        String[] target = s[index];
        for (int i = 0; i < target.length; i++) {
            path1.add(target[i]);
            getSubset1(s, index + 1);
            path1.remove(path1.size() - 1);
        }

    }


    private boolean isClique(List<List<String>> res1) {
        boolean flag = true;
        //判断所有组合中是否有一个为组合为团实例。若是则则flag为true，反之亦然
        for (List<String> item : res1) {
            //判断这个组合是不是团实例
            for (int i = 0; i < item.size() - 1; i++) {
                String ins1 = item.get(i);
                if (!adjacentInstance.containsKey(ins1)) {
                    flag = false;
                    continue;
                }

                for (int j = i + 1; j < item.size(); j++) { //遍历以tmp1[i].tmp2[i]为中心特征的邻居实例集
                    String ins2 = item.get(j);
                    int index = ins2.lastIndexOf(".");
                    String f = ins2.substring(0, index);
//                    System.out.println(ins2);
//                    System.out.println(adjacentInstance.get(ins1).toString());
//                    System.out.println("----");
//                    System.out.println(adjacentInstance.get(ins1).get(f).toString());

                    if (!adjacentInstance.get(ins1).containsKey(f)) {
                        flag = false;
                        break;
                    }

                    if (!adjacentInstance.get(ins1).get(f).contains(ins2)) { //tmp1[i].tmp2[i]的邻居实例集不包含实例ins
                        flag = false;
                        break;
                    }
                }

                if (flag == false) {
                    break;
                }
            }

            if (flag == true) {
                break;
            }
        }
        return flag;
    }

    private boolean isyQuasiClique(int edgenum, String ins, Set<String> cp, List<List<String>> s) {
        boolean flag = true;

        //生成所有包含ins的组合
        for (List<String> item : s) {
            item.add(ins);

            //判断这个组合是不是团实例
            for (int i = 0; i < item.size(); i++) {
                String ins1 = item.get(i);
                if (!adjacentInstance.containsKey(ins1)) {
                    flag = false;
                    continue;
                }

                Set<String> AF = adjacentFeature.get(ins1);
                HashSet<String> intersectionFeature = new HashSet<>();
                intersectionFeature.addAll(AF);
                intersectionFeature.retainAll(cp);
                if (intersectionFeature.size() < edgenum - 1) {
                    flag = false;
                    break;
                }

                int count = 0;
                for (int j = 0; j < item.size(); j++) { //遍历以tmp1[i].tmp2[i]为中心特征的邻居实例集
                    if (j != i) {
                        String ins2 = item.get(j);
                        int index = ins2.lastIndexOf(".");
                        String f = ins2.substring(0, index);
                        flag = false;
                        if (adjacentInstance.get(ins1).get(f).contains(ins2)) { //tmp1[i].tmp2[i]的邻居实例集包含实例ins
                            count++;
                        }

                        //如果实例ins1有edgenum条边则跳出循环
                        if (count == edgenum) {
                            flag = true;
                            break;
                        }
                    }
                }

                //如果flag == false则证明该组合不是yquasiclique实例，则跳出循环，执行下一个组合
                if (flag == false) {
                    break;
                }
            }
        }

        return flag;
    }

    //生成频繁空间社会并置模式
    private Set<String> gen_prevalent_spcolocations(Map<String, Double> candidates) {
        Set<String> preSet = new TreeSet<>();
        for (Map.Entry<String, Double> entry : candidates.entrySet()) {
            if (entry.getValue() >= min_spi) {
                preSet.add(entry.getKey());
            }
        }
        return preSet;
    }

    //由k阶模式生成k+1阶模式
    private Set<String> CandidatesGeneration(Set<String> preSet) {
        Set<String> candidate = new TreeSet<String>();
        int k = 0;
        if (preSet.isEmpty()) {
            return null;
        }

        String pattern = preSet.iterator().next(); //取出第一个元素

        String[] tmp = pattern.split(",");
        k = tmp.length;
        Set<String> F = fMap.keySet(); //存储所有特征

        path = new ArrayList<>();
        res = new HashSet<>();

        //生成F的所有k+1大小子集
        if (Math.ceil(gam * (k - 1)) == Math.ceil(gam * k)) {
            System.out.println("采用方法1生成候选模式");

            //通过定理2得到可能参与模式的特征的集合
            Set<String> newFSet = Filter_1(F, Math.ceil(gam * k));

//            System.out.println(F.size());
//            System.out.println(newFSet.size());

            String[] nums = newFSet.toArray(new String[0]);
            getSubSet(nums, 0, k + 1);
            for (Set<String> item1 : res) {
                StringBuilder sb = new StringBuilder();
                for (String f : item1) {
                    sb.append(f).append(",");
                }
                int index = sb.lastIndexOf(",");
                String item2 = sb.substring(0, index);

                //通过定理3过滤不会成为频繁模式的候选模式
                if (Filter_2(item2, Math.ceil(gam * k)) != null){
                    candidate.add(item2);
                }
            }

        }

        //通过PrevC_k生成所有k+1候选者
        else if (Math.ceil(gam * (k - 1)) < Math.ceil(gam * k)) {
            System.out.println("采用方法2生成候选模式");
//            Set<String> candidateSet = new HashSet<String>();
            List<String> list = new ArrayList<>();
            list.addAll(preSet);
            for (int i = 0; i < list.size(); i++) {
                String item1 = list.get(i);
                int index = item1.lastIndexOf(",");
                String prefix = item1.substring(0, index);
                String last1 = item1.substring(index + 1);
                for (int j = i + 1; j < list.size(); j++) {
                    String item2 = list.get(j);
                    if (item2.startsWith(prefix)) { // 有相同的前缀,也就是前k-1项相同
                        String last2 = item2.substring(index + 1);
                        String newItem = prefix;
                        if (last1.compareTo(last2) < 0) {
                            newItem = newItem + "," + last1 + "," + last2;
                        } else {
                            newItem = newItem + "," + last2 + "," + last1;
                        }
                        if (isPruned(newItem, preSet)) {
                            candidate.add(newItem);
                        }
                    }
                }
            }
//            ArrayList<String> list = new ArrayList<String>();
//            list.addAll(preSet); //将k阶模式加入list中
//            for (int i = 0; i < list.size(); i++) {
//                String item1 = list.get(i); //取出第i个k阶模式
//                int index1 = item1.lastIndexOf(",");
//                String prefix1 = item1.substring(0, index1); //k阶模式的前k-1项
//                String last1 = item1.substring(index1 + 1); //k阶模式的最后1项
//
//                for (int j = i + 1; j < list.size(); j++) { //将第i个k阶模式之后的模式与第i个k阶模式作比较
//                    String item2 = list.get(j); //取出第j个k阶模式
//                    int index2 = item2.lastIndexOf(",");
//                    String prefix2 = item2.substring(0, index2); //k阶模式的前k-1项
//                    String last2 = item2.substring(index2 + 1); //k阶模式的最后1项
//
//                    if (prefix1.equals(prefix2)) {
//                        String item3 = null;
//                        if (fMap.get(last1) < fMap.get(last2)) {
//                            item3 = prefix1 + "," + last1 + "," + last2;
//                        } else if (fMap.get(last1) == fMap.get(last2)) {
//                            if (last1.compareTo(last2) < 0) {
//                                item3 = prefix1 + "," + last1 + "," + last2;
//                            } else {
//                                item3 = prefix1 + "," + last2 + "," + last1;
//                            }
//                        } else {
//                            item3 = prefix1 + "," + last2 + "," + last1;
//                        }
//
//                        candidate.add(item3);
//                    }
//                }
//            }
        }
        return candidate;
    }

    /*
     * 根据向下闭合性质，判断一个候选模式是否可以剪枝
     */
    private boolean isPruned(String item, Set<String> prePatterns) {
        boolean flag = true;
        String[] tmp = item.split(",");
        for (int i = 0; i < tmp.length; i++) {
            StringBuilder builder = new StringBuilder();
            for (int j = 0; j < tmp.length; j++) {
                if (i != j) {
                    builder.append(tmp[j] + ",");
                }
            }
            int index = builder.lastIndexOf(",");
            String s = builder.substring(0, index);
            if (!prePatterns.contains(s)) {
                flag = false;
                break;
            }
        }
        return flag;
    }

    private String Filter_2(String item2, double value) {
        String[] fList = item2.split(",");
        double upi = Double.MAX_VALUE;
        for (int i = 0; i < fList.length; i++){
            double value1 = calculateUPI(fList[i], value, fList);
            if (value1 < upi) {
                upi = value1;
            }
        }
        if (upi >= min_spi){
//                    System.out.println(item2);
            return item2;
        }
        return null;
    }

    private Set<String> Filter_1(Set<String> F, double value) {
        //首先通过生成FMap得到<特征，<实例，相邻特征数量>>
        //再将相邻特征数量与[r*k]进行比较，用finsMap记住相邻特征数量>=[r*k]的实例.|AF(ij)|≥ ⌈γ⋅k⌉
        Map<String, List<String>> finsMap = countInsNum(F, value);

        //最后通过定理2，计算参与率上界upr,将upr<min_spi的特征移除，保留upr>=min_spi的特征得到新特征集newFSet
        Set<String> newFSet = genNewFSet(finsMap);
        return newFSet;
    }

    private double calculateUPI(String f, double value, String[] fList) {
        double value1 = 0.0;
        Map<String, List<String>> finsMap = new HashMap<>();
        Set<String> fSet = new HashSet<>();
        for (int i = 0; i < fList.length; i++){
            fSet.add(fList[i]);
        }

        List<String> insList = new ArrayList();
        insList.addAll(fInstance.get(f));
        for (int i = 0; i < insList.size(); i++) {
            String ins = insList.get(i);
            if (adjacentFeature.get(ins) != null) {
                Set<String> AFSet = adjacentFeature.get(ins); //取出ins的所有邻近特征
                AFSet.retainAll(fSet);
                if (AFSet.size() + 1 >= value) {
                    if (!finsMap.containsKey(f)) {
                        finsMap.put(f, new ArrayList<>());
                    }
                    finsMap.get(f).add(ins);
                }
            }
        }

        for (Map.Entry<String, List<String>> entry : finsMap.entrySet()){
            int num1 = entry.getValue().size();
            int num2 = fMap.get(f);
            value1 = (double) num1 / num2;
        }

        return value1;
    }

    private Set<String> genNewFSet(Map<String, List<String>> finsMap) {
        Set<String> newFSet = new HashSet<>();
        for (Map.Entry<String, List<String>> entry : finsMap.entrySet()){
            String f = entry.getKey();
            int num1 = entry.getValue().size();
            int num2 = fMap.get(f);
            double upr = (double) num1 / num2;
            if (upr >= min_spi){
                newFSet.add(f);
            }
        }

        return newFSet;
    }


    //首先得到<特征，<实例，相邻特征数量>>,
    //再将相邻特征数量与[r*k]进行比较，用finsMap:<特征，<实例1，实例2，...>>记住相邻特征数量>=[r*k]的实例
    private Map<String, List<String>> countInsNum(Set<String> F, double value) {
        Map<String, List<String>> finsMap = new HashMap<>();
        for (String f : F){
            List<String> insList = new ArrayList();
            insList.addAll(fInstance.get(f));
            for (int i = 0; i < insList.size(); i++) {
                String ins = insList.get(i);
                if (adjacentFeature.get(ins) != null) {
                    int afnum = adjacentFeature.get(ins).size(); //取出ins的所有邻近特征，计算其邻近特征数量得到adnum
                    if (afnum >= value) {
                        if (!finsMap.containsKey(f)) {
                            finsMap.put(f, new ArrayList<>());
                        }
                        finsMap.get(f).add(ins);
                    }
                }
            }
        }
        return finsMap;
    }

    private void getSubSet(String[] nums, int startIndex, int k) {
        if (path.size() == k) {
            res.add(new HashSet<>(path));
            return;
        }
        for (int i = startIndex; i < nums.length - (k - path.size()) + 1; i++) {
            path.add(nums[i]);
            getSubSet(nums, i + 1, k);
            path.remove(path.size() - 1);
        }
    }

    private Map<String, Double> computeSPICandidate(Set<String> candidates) {
        Map<String, Double> preMap = new HashMap<>();
        for (String candidate : candidates) {
            double SPI = SupportComputation(candidate);
//            System.out.println(SPI);
            if (SPI == 0) {
                continue;
            }
            this.sumspi = this.sumspi + SPI;
            this.sumcount = this.sumcount + 1;

            if (this.minspi > SPI) {
                this.minspi = SPI;
            }
            if (this.maxspi < SPI) {
                this.maxspi = SPI;
            }
//           System.out.println(candidate + "\t\t\t" + SPI);
            preMap.put(candidate, SPI);
        }
        return preMap;
    }

    //计算频繁模式
    private Map<String, Double> select_prevalent_colocation1(
            Set<String> candidateSet) {
        Map<String, Double> patternMap = new HashMap<>();
        for (String candidate : candidateSet) {
            double support = SupportComputation(candidate);
            //if(candidate.equals("O,P,W")){ System.out.println("O,P,W:"+support);}
            if (support >= this.min_spi) {
                patternMap.put(candidate, support);
            }
        }
        return patternMap;
    }

    public void run(String output) {
        int k = 2;
//        readInstance(input);
//        calculateMaxInsNumber();
        Map<String, Double> preMap = new HashMap<>();

//        long start = System.currentTimeMillis();
//        readNeighbor (spdist);
//        long end = System.currentTimeMillis();
//        System.out.println("2-size runtime:" + (end - start) / 1000.0 + "s");

        Set<String> candidateSet = gen_candidate_sizeTwo_colocation(); //二阶候选模式
        System.out.println(k + "-size candidate patterns：" + candidateSet.size());

        preMap = select_prevalent_colocation1(candidateSet); //生成二阶频繁并置模式
        System.out.println(k + "-size prevalence patterns：" + preMap.size());
        int sum = 0;
        sum += preMap.size();

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(new File(output)));
            writer.write("频繁模式\t\t\t参与度");
            writer.newLine();
            Set<String> preSet = preMap.keySet();
            write(preMap, preSet, writer);
            while (preMap.size() != 0) {
                k++;
                Set<String> candidates = CandidatesGeneration(preSet); //生成候选模式
                if (candidates == null) {
                    break;
                }
                System.out.println(k + "阶 候选模式： " + candidates.size());
                preMap = computeSPICandidate(candidates);
//                System.out.println(k + "阶候选模式数量：" + preMap.size());
                System.out.println(k + "阶候选并置模式数：" + preMap.size());
                preSet = gen_prevalent_spcolocations(preMap);
//                System.out.println(k + "阶频繁并置模式数量：" + preSet.size());
                System.out.println(k + "阶频繁并置模式数：" + preSet.size());
                sum += preSet.size();
                write(preMap, preSet, writer);
            }
            System.out.println("总频繁空间并置模式数：" + sum);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    private void computeMaxMinAvgSPI(String input, String spdist){
//        int k = 2, count = 0;
//        double sumspi = 0, max_spi = 0, min_spi = Double.MAX_VALUE, avg_spi = 0;
//        readInstance(input);
//        Map<String, Double> preMap = new HashMap<>();
//        preMap = readNeighbor(spdist);//生成二阶候选模式
//        count += preMap.size();
//        for (Map.Entry<String, Double> entry : preMap.entrySet()){
//            double spitmp = entry.getValue();
//            if(spitmp > max_spi){
//                max_spi = spitmp;
//            }
//            if (spitmp < min_spi){
//                min_spi = spitmp;
//            }
//            sumspi += spitmp;
//        }
//        Set<String> preSet = new HashSet<>();
//        preSet = gen_prevalent_spcolocations(preMap); //生成二阶频繁并置模式
//
//        while (preMap.size() != 0) {
//            k++;
//            Set<String> candidates = CandidatesGeneration(preSet); //生成候选模式
//            if (candidates == null) {
//                break;
//            }
//            preMap = computeSPICandidate(candidates);
//            count += preMap.size();
//            for (Map.Entry<String, Double> entry : preMap.entrySet()){
//                double spitmp = entry.getValue();
//                if(spitmp > max_spi){
//                    max_spi = spitmp;
//                }
//                if (spitmp < min_spi){
//                    min_spi = spitmp;
//                }
//                sumspi += spitmp;
//            }
//            preSet = gen_prevalent_spcolocations(preMap);
//        }
//        avg_spi = sumspi / count;
//
//
//        System.out.println("Max_SPI:" + max_spi + "\n" + "Min_SPI:" + min_spi + "\n" + "Avg_SPI:" + avg_spi);
//    }

    private void write(Map<String, Double> preMap, Set<String> preSet, BufferedWriter writer) throws IOException {
        TreeSet<String> set = new TreeSet<String>();
        set.addAll(preSet);
        for (String item : set) {
            writer.write(item + "\t\t\t" + preMap.get(item));
            writer.newLine();
        }
        writer.flush();
    }

    public static void main(String[] args) {
        double[] gam = {0.5}; //[0.5, 1.0]
        double d = 200;
        double min_spi = 0.2;
        String input = "data/POI_NYC.txt";
        for (int i = 0; i < gam.length; i++) {
            System.out.println("--------------------" + "d=" + d + ", min_spi=" + min_spi + ", gamma=" + gam[i] + "--------------------");
            String spdist = "data/neighbordata/PSPMdist(" + d + ")_POI_NYC.txt";
            String output = "result/try_out_PSPM_dist(" + d + "," + min_spi + "," + gam[i] + ")_POI_NYC.txt";
            PrevalenceSpatialPatternMining PSCPM = new PrevalenceSpatialPatternMining(gam[i], min_spi);
            PSCPM.readInstance(input);
            PSCPM.readNeighbor (spdist);
//        PSCPM.computeMaxMinAvgSPI(input, spdist);
            long start = System.currentTimeMillis();
            PSCPM.run(output);
//        System.out.println(PSCPM.maxInsNum);

            System.out.println("Max_SPI:" + PSCPM.maxspi + "\n" + "Min_SPI:" + PSCPM.minspi + "\n" + "Avg_SPI:" + PSCPM.sumspi / PSCPM.sumcount);
            long end = System.currentTimeMillis();
            System.out.println("runtime:" + (end - start) / 1000.0 + "s");
            //            PSCPM.computeMaxMinAvgSPI(input, spdist);
        }
    }
}