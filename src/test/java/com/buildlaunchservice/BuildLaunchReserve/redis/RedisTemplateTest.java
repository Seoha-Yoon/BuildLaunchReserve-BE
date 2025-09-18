package com.buildlaunchservice.BuildLaunchReserve.redis;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SpringBootTest
public class RedisTemplateTest {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private String key = "testKey01";

    @AfterEach
    void afterAll() {
        redisTemplate.delete(key);
    }

    @Test
    public void stringTest() {
        ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
        valueOperations.set(key, "1");

        final String result01 = valueOperations.get(key);
        Assertions.assertThat(result01).isEqualTo("1");


        final String result02 = valueOperations.get(key);
        Assertions.assertThat(result02).isEqualTo("1");
    }

    @Test
    public void listTest() {
        ListOperations<String, String> stringStringListOperations = redisTemplate.opsForList();
        stringStringListOperations.rightPush(key, "H");
        stringStringListOperations.rightPush(key, "i");
        stringStringListOperations.rightPushAll(key, " ", "b", "u", "i", "l", "d");

        final String indexOfFirst = stringStringListOperations.index(key, 1);
        final Long size = stringStringListOperations.size(key);
        final List<String> resultString = stringStringListOperations.range(key, 0, 7);

        Assertions.assertThat(indexOfFirst).isEqualTo("i");
        Assertions.assertThat(size).isEqualTo(8);
        Assertions.assertThat(resultString).isEqualTo(Arrays.asList(new String[]{"H", "i", " ", "b", "u", "i", "l", "d"}));
    }

    @Test
    public void setTest() {
        SetOperations<String, String> stringStringSetOperations = redisTemplate.opsForSet();
        stringStringSetOperations.add(key, "H");
        stringStringSetOperations.add(key, "i");

        final Set<String> members = stringStringSetOperations.members(key);
        final Long size = stringStringSetOperations.size(key);

        StringBuffer stringBuffer = new StringBuffer();
        final Cursor<String> cursor = stringStringSetOperations.scan(key, ScanOptions.scanOptions().match("*").count(3).build());
        while(cursor.hasNext()) {
            stringBuffer.append(cursor.next());
        }

        //Assertions.assertThat(members.toArray()).isEqualTo(new String[]{"H", "i"});
        Assertions.assertThat(size).isEqualTo(2);
        //Assertions.assertThat(stringBuffer.toString()).isEqualTo("Hi");
    }

    @Test
    public void sortedSetTest() {
        ZSetOperations<String, String> stringStringZSetOperations = redisTemplate.opsForZSet();
        stringStringZSetOperations.add(key, "H", 1);
        stringStringZSetOperations.add(key, "i", 2);
        stringStringZSetOperations.add(key, "!", 7);
        stringStringZSetOperations.add(key, "~", 3);

        final Set<String> range = stringStringZSetOperations.range(key, 0, 3);
        final Long size = stringStringZSetOperations.size(key);
        final Set<String> rangeByScore = stringStringZSetOperations.rangeByScore(key, 0, 7);

        Assertions.assertThat(range.toArray()).isEqualTo(new String[]{"H", "i", "~", "!"});
        Assertions.assertThat(size).isEqualTo(4);
        Assertions.assertThat(rangeByScore.toArray()).isEqualTo(new String[]{"H", "i", "~", "!"});
    }

    @Test
    public void hashTest() {
        HashOperations<String, Object, Object> stringObjectObjectHashOperations = redisTemplate.opsForHash();
        stringObjectObjectHashOperations.put(key, "test01", "A");
        stringObjectObjectHashOperations.put(key, "test02", "B");
        stringObjectObjectHashOperations.put(key, "test03", "C");

        final Object test01 = stringObjectObjectHashOperations.get(key, "test01");
        final Map<Object, Object> entries = stringObjectObjectHashOperations.entries(key);
        final Long size = stringObjectObjectHashOperations.size(key);

        Assertions.assertThat(test01).isEqualTo("A");
        Assertions.assertThat(entries.get("test02")).isEqualTo("B");
        Assertions.assertThat(size).isEqualTo(3);
    }
}
