import redis
import uuid
import time
from config.config import (
    redis_host, redis_port, redis_password, redis_db, redis_max_connections
)

class RedisClient:
    _pool = None
    _instance = None

    @classmethod
    def get_pool(cls):
        if cls._pool is None:
            cls._pool = redis.ConnectionPool(
                host=redis_host,
                port=redis_port,
                password=redis_password,
                db=redis_db,
                max_connections=redis_max_connections,
                decode_responses=True
            )
        return cls._pool

    @classmethod
    def get_instance(cls):
        if cls._instance is None:
            cls._instance = redis.Redis(connection_pool=cls.get_pool())
        return cls._instance

# 全局redis实例，推荐通过 RedisClient.get_instance() 拿 redis.Redis 对象
redis_client = RedisClient.get_instance()



class RedisLock:
    def __init__(self, key, timeout=10):
        self.key = key
        self.timeout = timeout
        self._redis = RedisClient.get_instance()
        self._lock_value = str(uuid.uuid4())

    def acquire(self):
        retry_times = 20
        for _ in range(retry_times):
            # setnx，成功则获得锁（设置过期时间，避免死锁）
            if self._redis.set(self.key, self._lock_value, ex=self.timeout, nx=True):
                return True
            time.sleep(0.05)
        return False

    def release(self):
        # 用Lua脚本保证原子性，只删除自己加的锁
        script = """
        if redis.call('get', KEYS[1]) == ARGV[1]
        then
            return redis.call('del', KEYS[1])
        else
            return 0
        end
        """
        self._redis.eval(script, 1, self.key, self._lock_value)

