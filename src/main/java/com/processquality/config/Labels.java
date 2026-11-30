package com.processquality.config;
import org.springframework.stereotype.Component;
import java.util.Map;
// DB에는 영어 코드를 보관하고 화면에서만 일본어로 표시한다.
@Component("labels")
public class Labels {
    private static final Map<String,String> TEXT=Map.ofEntries(
        Map.entry("FLUTE","溝加工"),Map.entry("THREAD","ねじ加工"),Map.entry("CHAMFER","面取り加工"),Map.entry("INSPECTION","検査"),
        Map.entry("TOUCH","タッチ"),Map.entry("DUPLICATE_MACHINING","二重加工"),Map.entry("DIMENSIONAL_DEFECT","寸法不良"),Map.entry("OTHER_LOSS","その他（紛失）"),
        Map.entry("WAITING","作業待ち"),Map.entry("IN_PROGRESS","作業中"),Map.entry("COMPLETED","完了"));
    public String jp(String code){return code==null?"—":TEXT.getOrDefault(code,code);}
    public String rate(Number bad,Number total){if(total==null || total.doubleValue()==0 || bad==null)return "—";return String.format(java.util.Locale.ROOT,"%.2f%%",bad.doubleValue()/total.doubleValue()*100);}
}
