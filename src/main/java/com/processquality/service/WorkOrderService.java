package com.processquality.service;
import com.processquality.dto.*;
import com.processquality.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class WorkOrderService {
    private final WorkOrderMapper workOrderMapper;
    private final WorkProcessMapper workProcessMapper;
    private final ProductMapper productMapper;
    private final DefectMapper defectMapper;
    private final WorkSequenceMapper workSequenceMapper;
    private static final List<String> ORDER=List.of("FLUTE","THREAD","CHAMFER","INSPECTION");
    private static final int WORK_PAGE_SIZE = 10;

    // 관리자 현황판은 전체 작업을 조회하므로 페이지 제한을 적용하지 않는다.
    public List<WorkOrderDTO> findAll() {
        return workOrderMapper.findAll();
    }

    // 검색 건수와 현재 페이지의 데이터를 같은 읽기 트랜잭션에서 조회한다.
    @Transactional(readOnly = true)
    public WorkOrderPageDTO searchPage(String workNo, String edp,
                                       Integer departmentId, int page) {
        int totalCount = workOrderMapper.countSearch(workNo, edp, departmentId);
        int totalPages = Math.max(1, (totalCount + WORK_PAGE_SIZE - 1) / WORK_PAGE_SIZE);

        // 잘못된 페이지 번호나 검색 결과가 줄어든 경우에도 유효한 페이지로 이동한다.
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int offset = (currentPage - 1) * WORK_PAGE_SIZE;

        List<WorkOrderDTO> works = workOrderMapper.findPage(
                workNo, edp, departmentId, WORK_PAGE_SIZE, offset);
        return new WorkOrderPageDTO(works, totalCount, currentPage, totalPages, offset);
    }

    public List<WorkProcessDTO> findActiveProcesses() { return workProcessMapper.findActiveProcesses(); }
    public WorkOrderDTO findById(Long id) { return workOrderMapper.findById(id); }
    public List<WorkProcessDTO> processes(Long id) { return workProcessMapper.findByWorkId(id); }
    public WorkProcessDTO active(Long id) { return workProcessMapper.active(id); }
    public List<DepartmentDTO> departments() { return workProcessMapper.departments(); }
    public List<DefectDTO> defects(Long id) { return defectMapper.findByWorkId(id); }
    public List<DefectTypeDTO> types() { return defectMapper.types(); }
    // 불량 유형은 분자에만, 제품 사이즈는 생산량과 불량 양쪽에 적용한다.
    @Transactional(readOnly = true)
    public List<StatisticsDTO> processStatistics(String size, Integer typeId) {
        return defectMapper.processStatistics(size, typeId);
    }

    @Transactional(readOnly = true)
    public StatisticsDTO productStatistics(String size, Integer typeId) {
        return defectMapper.productStatistics(size, typeId);
    }

    @Transactional(readOnly = true)
    public List<StatisticsDTO> workerStatistics(Integer departmentId) {
        return defectMapper.workerStatistics(departmentId);
    }

    // 작업번호 생성과 플루트 투입은 동시에 성공하거나 함께 취소된다.
    @Transactional
    public String create(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0 || productId == null) {
            throw new IllegalArgumentException("製品と投入数量を確認してください。");
        }
        ProductDTO product = productMapper.lockById(productId);
        if (product == null) throw new IllegalArgumentException("製品が存在しません。");
        String size = product.getSize();
        ProductService.validateEdp(product.getEdp(), size);

        // M4/M5/M6 각각의 마지막 번호를 잠근 뒤 1씩 증가시킨다.
        Integer last = workSequenceMapper.lockNumber(size);
        if (last == null) throw new IllegalArgumentException("作業番号の設定を確認してください。");
        if (last >= 999) throw new IllegalArgumentException("このサイズの作業番号が上限に達しました。");
        int next = last + 1;
        String workNo = size.substring(1) + String.format(java.util.Locale.ROOT, "%03d", next);
        workSequenceMapper.updateNumber(size, next);

        WorkOrderDTO w = new WorkOrderDTO();
        w.setWorkNo(workNo);
        w.setProductId(productId);
        w.setQuantity(quantity);
        workOrderMapper.insert(w);
        insertProcess(w.getWorkId(), "FLUTE", quantity);
        return workNo;
    }

    // 관리자: 미완료 작업의 불량과 공정 이력을 먼저 삭제한다.
    // 중간 실패 시 모두 롤백하며 발행된 작업번호는 재사용하지 않는다.
    @Transactional
    public void delete(Long workId) {
        WorkOrderDTO work = workOrderMapper.lockById(workId);
        if (work == null) throw new IllegalArgumentException("作業が存在しません。");
        if (!"IN_PROGRESS".equals(work.getStatus())) {
            throw new IllegalArgumentException("完了した作業は削除できません。");
        }
        defectMapper.deleteByWorkId(workId);
        workProcessMapper.deleteByWorkId(workId);
        workOrderMapper.deleteById(workId);
    }
    private void insertProcess(Long workId,String name,int quantity) {
        Integer id=departments().stream().filter(d->name.equals(d.getDepartmentName())).findFirst()
            .orElseThrow(()->new IllegalArgumentException("工程マスタを確認してください。")).getDepartmentId();
        WorkProcessDTO p=new WorkProcessDTO(); p.setWorkId(workId); p.setDepartmentId(id); p.setInputQuantity(quantity);
        workProcessMapper.insert(p);
    }
    // 작업 행을 잠가 같은 작업번호의 동시 변경을 순서대로 처리한다.
    private WorkProcessDTO lockActive(Long workId,Long processId) {
        WorkOrderDTO w=workOrderMapper.lockById(workId);
        if(w==null || !"IN_PROGRESS".equals(w.getStatus())) throw new IllegalArgumentException("作業が終了しているか、存在しません。");
        WorkProcessDTO p=workProcessMapper.active(workId);
        if(p==null || !p.getProcessId().equals(processId)) throw new IllegalArgumentException("現在の工程を再確認してください。");
        return p;
    }
    @Transactional
    public void start(Long workId, Long processId, String workerName) {
        WorkProcessDTO p = lockActive(workId, processId);
        if (workerName == null || workerName.isBlank() || workerName.trim().length() > 30) {
            throw new IllegalArgumentException("作業者名を1～30文字で入力してください。");
        }
        // 한 작업번호의 공정별 담당자는 작업 시작 시 한 명으로 확정한다.
        if (!"WAITING".equals(p.getStatus()) || workProcessMapper.start(processId, workerName.trim()) != 1) {
            throw new IllegalArgumentException("既に作業が開始されています。");
        }
    }
    @Transactional
    public void registerDefect(Long workId,Long processId,DefectDTO defect) {
        WorkProcessDTO p=lockActive(workId,processId);
        if(!"IN_PROGRESS".equals(p.getStatus())) throw new IllegalArgumentException("先に作業を開始してください。");
        if(defect.getQuantity()==null || defect.getQuantity()<=0 || defect.getQuantity()>p.getInputQuantity()-p.getDefectQuantity()) throw new IllegalArgumentException("不良数量が残数量を超えています。");
        if (p.getWorkerName() == null || p.getWorkerName().isBlank()) {
            throw new IllegalArgumentException("現在の工程に作業者が登録されていません。");
        }
        if(defect.getRemark()!=null && defect.getRemark().length()>500) throw new IllegalArgumentException("備考は500文字以内です。");
        // 같은 작업번호의 현재 또는 이전 공정만 발생 공정으로 선택할 수 있다.
        WorkProcessDTO origin = processes(workId).stream()
            .filter(x -> x.getDepartmentId().equals(defect.getOriginDepartmentId())
                && ORDER.indexOf(x.getDepartmentName()) <= ORDER.indexOf(p.getDepartmentName()))
            .findFirst().orElseThrow(() -> new IllegalArgumentException("発生工程を確認してください。"));
        if (types().stream().noneMatch(t -> t.getDefectTypeId().equals(defect.getDefectTypeId()))) {
            throw new IllegalArgumentException("不良種類を確認してください。");
        }
        // 화면에서 전달된 이름을 신뢰하지 않고 DB의 공정 담당자로 자동 귀속한다.
        defect.setWorkId(workId);
        defect.setDetectedDepartmentId(p.getDepartmentId());
        defect.setWorkerName(p.getWorkerName());
        defect.setOriginWorkerName(origin.getWorkerName());
        defectMapper.insert(defect);
    }
    // 공정 완료 시 발견 수량만 차감한다. 발생 공정은 통계용으로만 사용한다.
    @Transactional
    public void complete(Long workId,Long processId) {
        WorkProcessDTO p=lockActive(workId,processId);
        if(!"IN_PROGRESS".equals(p.getStatus())) throw new IllegalArgumentException("先に作業を開始してください。");
        int output=Math.toIntExact(p.getInputQuantity()-p.getDefectQuantity());
        if(output<0 || workProcessMapper.complete(processId,output)!=1) throw new IllegalArgumentException("数量または工程状態を確認してください。");
        int index=ORDER.indexOf(p.getDepartmentName());
        if(index<0) throw new IllegalArgumentException("工程マスタが正しくありません。");
        if(output==0 || index==ORDER.size()-1) workOrderMapper.complete(workId);
        else insertProcess(workId,ORDER.get(index+1),output);
    }
}
