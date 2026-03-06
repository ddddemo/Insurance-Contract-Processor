package uz.uzum.insurance.common.logging;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author i.kadirov on 18/06/23
 * @project uzum-commons
 * <p>
 * LogType is an enum that contains log types.
 */

@Getter
@RequiredArgsConstructor
public enum LogType {

    REQUEST("request"),
    RESPONSE("response"),
    SMPP("smpp"),
    QUEUE("queue"),
    CUSTOM("custom"),
    ACTIVE_MQ("active_mq"),
    ACTIVE_MQ_INBOUND("active_mq_inbound"),
    RABBIT_MQ("rabbit_mq"),
    KAFKA("kafka"),
    DB("db"),
    HTTP("http");

    private final String key;

}
