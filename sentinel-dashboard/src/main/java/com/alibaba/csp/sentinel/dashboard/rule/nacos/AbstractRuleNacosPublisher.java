/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.csp.sentinel.dashboard.rule.nacos;

import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.csp.sentinel.dashboard.datasource.entity.rule.RuleEntity;
import com.alibaba.csp.sentinel.dashboard.rule.DynamicRulePublisher;
import com.alibaba.csp.sentinel.slots.block.Rule;
import com.alibaba.csp.sentinel.util.AssertUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.ConfigType;

/**
 * @author Hccake
 * @since 2.0.0
 */
public abstract class AbstractRuleNacosPublisher<R extends RuleEntity> implements DynamicRulePublisher<List<R>> {
    private final ConfigService configService;
    private final String groupId;
    private final String dataIdPostFix;

    protected AbstractRuleNacosPublisher(ConfigService configService, String groupId, String dataIdPostFix) {
        this.configService = configService;
        this.groupId = groupId;
        this.dataIdPostFix = dataIdPostFix;
    }

    @Override
    public void publish(String app, List<R> ruleEntityList) throws Exception {
        AssertUtil.notEmpty(app, "app name cannot be empty");
        if (ruleEntityList == null) {
            return;
        }

        // 转换为 rule 存储，方便客户端使用
        List<Rule> rules = ruleEntityList.stream().map(RuleEntity::toRule).collect(Collectors.toList());
        configService.publishConfig(app + this.dataIdPostFix, this.groupId, convertRulesToString(rules), ConfigType.JSON.getType());

        // 存一份 entity 给 dashboard 回显编辑
        configService.publishConfig(app + this.dataIdPostFix + NacosConfigConstants.DASHBOARD_DATA_ID_SUBFIX,
                this.groupId, convertRuleEntitiesToString(ruleEntityList), ConfigType.JSON.getType());

    }

    protected String convertRulesToString(List<Rule> rules) {
        return JSON.toJSONString(rules);
    }

    protected String convertRuleEntitiesToString(List<R> ruleEntities) {
        return JSON.toJSONString(ruleEntities);
    }

}
