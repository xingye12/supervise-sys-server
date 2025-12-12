/*******************************************************************************
 * Copyright © 2016 TangDongxin
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the "Software"),
 * to deal in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included
 * in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 * TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 * OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *
 ******************************************************************************/

package com.example.supervise.register.web;

import com.alibaba.fastjson.JSON;
import com.example.supervise.register.data.Common;
import com.example.supervise.common.data.Server;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.web.bind.annotation.*;


@RestController
@EnableAutoConfiguration
public class CheckServerController {
    
    @RequestMapping(value = "/servers", method = RequestMethod.GET)
    @ResponseBody
    public String getServerList() {
        return JSON.toJSONString(Common.SERVERS.getServers().values());
    }
    
    @RequestMapping(value = "/server", method = RequestMethod.GET)
    @ResponseBody
    public String getServerStatus(@RequestParam String id) {
        if (null == id || "".equals(id)) {
            return "{}";
        } else {
            Server server = Common.SERVERS.getServers().get(id);
            if (server == null) {
                return "{}";
            } else {
                return server.toString();
            }
        }
    }
}
