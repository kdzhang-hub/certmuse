package org.dromara.common.log.event;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.dromara.common.core.utils.ServletUtils;
import org.dromara.common.satoken.utils.LoginHelper;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录事件
 *
 * @author Lion Li
 */

@Data
public class LoginInfoEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 登录状态 0成功 1失败
     */
    private String status;

    /**
     * 提示消息
     */
    private String message;

    private String clientIp;
    private String userAgent;
    private String clientId;

    /** 在发布事件前提取日志字段，避免异步监听器访问已回收的请求。 */
    public void setRequest(HttpServletRequest request) {
        clientIp = request == null ? null : ServletUtils.getClientIP(request);
        userAgent = request == null ? null : request.getHeader("User-Agent");
        clientId = request == null ? null : request.getHeader(LoginHelper.CLIENT_KEY);
    }

    /**
     * 其他参数
     */
    private Object[] args;

}
