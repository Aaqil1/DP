package com.cantor.cfsecured.datahub.scheduler;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.ObjectMapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
public class SwapAllocationScheduler {

    private DataEventService dataEventService;

    @Value("${swap.allocation.flag:false}")
    private boolean schedulerFlag;

    @Autowired
    public SwapAllocationScheduler(DataEventService dataEventService) {
        this.dataEventService = dataEventService;
    }

    @Scheduled(cron = "${swap.allocation.schedule}")
    public void createEventForSwapAllocationInfoLoad() {

        log.info(" Trigger SwapAllocation Info data load --");

        LocalDate date = LocalDate.now();

        Map<String, Object> paramMap = new LinkedHashMap<String, Object>();
        paramMap.put(Constants.REPORT_DATE_PARAM, DateUtils.getStringDateFromLocalDate(date, DateUtils.YYYY_MM_DD));
        String params = ObjectMapperUtil.getUpdatedParamsJson(paramMap);

        if (schedulerFlag) {
            this.dataEventService.createDataEvent(Constants.SWAP_ALLOCATION, date, Constants.EOD, params);
            log.info(" The event created for SwapAllocation info data load for {} ", date);
        } else {
            log.info(" The event NOT created for SwapAllocation, schedulerFlag is False {} ", date);
        }
    }
}
