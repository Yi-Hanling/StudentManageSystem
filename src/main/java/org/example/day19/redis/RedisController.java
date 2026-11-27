package org.example.day19.redis;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/redis")
public class RedisController {

    private final RedisService redisService;

    public RedisController(RedisService redisService) {
        this.redisService = redisService;
    }

    @PostMapping("/set")
    public String set(
            @RequestParam String key,
            @RequestParam String value) {

        redisService.set(key, value);
        return "保存成功";
    }

    @PostMapping("/setExpire")
    public String setExpire(
            @RequestParam String key,
            @RequestParam String value,
            @RequestParam long seconds) {

        redisService.setWithExpire(key, value, seconds);
        return "保存成功";
    }

    @GetMapping("/get")
    public String get(@RequestParam String key) {
        return redisService.get(key);
    }

    @DeleteMapping("/delete")
    public String delete(@RequestParam String key) {
        Boolean result = redisService.delete(key);
        return Boolean.TRUE.equals(result) ? "删除成功" : "数据不存在";
    }

    @GetMapping("/exists")
    public Boolean exists(@RequestParam String key) {
        return redisService.exists(key);
    }
}