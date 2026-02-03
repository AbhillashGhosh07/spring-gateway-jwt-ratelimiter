package com.gateway.service;

import org.springframework.beans.factory.annotation.Autowired;
import redis.clients.jedis.Jedis;
import org.springframework.stereotype.Service;

import com.gateway.config.RateLimiterProperties;
import com.gateway.config.RedisProperties;

@Service
public class RedisTokenBucketService {

	@Autowired
	private RateLimiterProperties rateLimiterProperties;
	
	@Autowired
	private RedisProperties redisProperties;
	
	public boolean consumeToken(String clientId)
	{
		String tokenKey = "rate_limiter:tokens:" + clientId;
		String lastRefillKey = "rate_limiter:last_refill:" + clientId;
		//redis.clients.jedis.Jedis resource = redisProperties.getjedisPool().getResource();
		
		try(Jedis jedis = redisProperties.getjedisPool().getResource())
		{
			long now = System.currentTimeMillis();
			
			//Step 1: Refill the token
			String lastRefillStr=jedis.get(lastRefillKey);
			
			if(lastRefillStr==null)
			{
				// First time: initialize bucket
				jedis.set(tokenKey, String.valueOf(rateLimiterProperties.getCapacity()));
				jedis.set(lastRefillKey, String.valueOf(now));
			}
			else
			{
				long lastRefillTime = Long.parseLong(lastRefillStr); 
				long elapsedTime = now - lastRefillTime;
				
				if(elapsedTime>=0)
				{
					long tokensToAdd = (elapsedTime * rateLimiterProperties.getRefillRate()) / 1000;
					
					if(tokensToAdd>0)
					{
						String tokenStr = jedis.get(tokenKey);
						long currentTokens = tokenStr!=null ? Long.valueOf(tokenStr) : Long.valueOf(rateLimiterProperties.getCapacity());
						long newTokens = Math.min(rateLimiterProperties.getCapacity(), currentTokens + tokensToAdd);
						
						jedis.set(tokenKey, String.valueOf(newTokens)); 
						jedis.set(lastRefillKey, String.valueOf(now));
					}
				}
			}
			
			// --- Step 2: Check and decrement --- S
			String tokenStr = jedis.get(tokenKey); 
			long currentTokens = tokenStr != null ? Long.parseLong(tokenStr) : rateLimiterProperties.getCapacity(); 
			if (currentTokens <= 0) 
			{ // No tokens left → deny request 
				return false; 
			} 
			long decremented = jedis.decr(tokenKey); 
			return decremented >= 0; // Allowed if still non-negative
		}
	}
}
