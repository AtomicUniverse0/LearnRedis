-- 锁释放的过程中， 查看 与 删除 这俩操作之间，应该保持一致性
local key = KEYS[1];
local exceptedValue = ARGV[1];

local value = redis.call("get", key);

if(value == exceptedValue) then
	redis.call("del", key);
	return 1;
else
	return 0;
end