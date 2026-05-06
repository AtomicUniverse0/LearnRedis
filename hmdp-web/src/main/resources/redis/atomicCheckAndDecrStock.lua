-- 返回为0，代表扣减成功
-- 返回为1，代表库存不足
-- 返回为2，代表用户已经购买过了

local userId = ARGV[1]
local voucherId = ARGV[2]

local stockKey = "seckill:stock:" .. voucherId
local orderKey = "seckill:order:" .. voucherId

-- 1. 判断库存是否充足
if( tonumber(redis.call("get", stockKey)) <= 0) then
    return 1;
end
-- 2. 判断用户是否已经购买过了
if( redis.call("sismember", orderKey, userId)) == 1 then
    return 2;
end

-- 3. 扣减库存
redis.call("incrby", stockKey, -1)

-- 4. 将用户添加到购买列表中
redis.call("sadd", orderKey, userId)

return 0;