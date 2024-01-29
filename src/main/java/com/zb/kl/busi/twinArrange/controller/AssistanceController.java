package com.zb.kl.busi.twinArrange.controller;

import com.zb.kl.busi.twinArrange.assistance.JSCodeSegment;
import com.zb.kl.busi.twinArrange.assistance.JSCodeSegmentCollection;
import com.zb.kl.busi.twinArrange.assistance.JSCodeSegments;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;

/**
 *
 *
 * @author demo2
 * @since 2019-12-18
 */
@Slf4j
@Api(value = "辅助代码",tags = "辅助代码")
@RestController
@RequestMapping("/definition/assistance")
public class AssistanceController {

  private static final Logger LOG = LoggerFactory.getLogger(AssistanceController.class);

  public static Constructor getJSCodeSegmentCollectionContructor() {

    Constructor constructor = new Constructor(JSCodeSegmentCollection.class);

    TypeDescription segmentsDescroption = new TypeDescription(JSCodeSegments.class);
    segmentsDescroption.putListPropertyType("segments", JSCodeSegment.class);
    constructor.addTypeDescription(segmentsDescroption);

    TypeDescription segmentCollectionDescription = new TypeDescription(JSCodeSegmentCollection.class);
    segmentCollectionDescription.putListPropertyType("segments", JSCodeSegments.class);
    constructor.addTypeDescription(segmentCollectionDescription);

    return constructor;
  }

  @GetMapping(path = "/jscode/segments")
  public APIResponse getJScodSegments() {

//    if (null == jsCodeSegmentCollection) {
//      return APIResponse.failure(1, "Load javascript code segments failed.", null);
//    }
    JSCodeSegmentCollection jsCodeSegmentCollection = new JSCodeSegmentCollection();
    Yaml yaml = new Yaml(getJSCodeSegmentCollectionContructor());
    LOG.info("Load Javascript code segment entity starting...");

    InputStream yaml_conf = null;
    try {

      yaml_conf = AssistanceController.class.getClassLoader().getResourceAsStream("js_code_segments.yaml");
      if (null == yaml_conf) {

        LOG.warn("Javascript code segment configuation file not found.");
      } else {

        jsCodeSegmentCollection = yaml.load(yaml_conf);

        LOG.info("Load Javascript code segment entity successful.");
      }
    } finally {

      if (null != yaml_conf) {

        try {

          yaml_conf.close();
        } catch (Exception e) {

          LOG.error("Close the Javascript code segment configuation file error.", e);
        }
      }
    }

    return APIResponse.success(jsCodeSegmentCollection.getSegments());
  }


}


