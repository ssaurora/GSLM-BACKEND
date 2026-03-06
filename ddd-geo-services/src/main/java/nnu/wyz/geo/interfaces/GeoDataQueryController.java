package nnu.wyz.geo.interfaces;

import nnu.wyz.geo.domain.common.CommonResult;
import nnu.wyz.geo.application.query.GeoDataQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/dsc/data-query")
public class GeoDataQueryController {

    @Autowired
    private GeoDataQueryService queryService;

    @GetMapping(value = "/fields/{vectorSId}")
    public CommonResult<List<String>> getFields(@PathVariable("vectorSId") String vectorSId) {
        return queryService.getFields(vectorSId);
    }

    @GetMapping(value = "/attrs/{vectorSId}")
    public CommonResult<List<Map<String, Object>>> getAttrs(@PathVariable("vectorSId") String vectorSId) {
        return queryService.getAttrs(vectorSId);
    }

    @GetMapping(value = "/unique-values/{vectorSId}/{field}/{method}")
    public CommonResult<List> getUniqueValues(@PathVariable("vectorSId") String vectorSId, @PathVariable String field, @PathVariable String method) {
        return queryService.getUniqueValues(vectorSId, field, method);
    }

    @GetMapping(value = "/feature-count/{vectorSId}")
    public CommonResult<Integer> getFeatureCount(@PathVariable("vectorSId") String vectorSId) {
        return queryService.getFeatureCount(vectorSId);
    }
}
