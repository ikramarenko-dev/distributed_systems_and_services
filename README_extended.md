## Capstone project: Microservices application with Spring Boot and Netflix OSS


### Objective:
Getting practical skills in development of a microservices application using Spring Boot and Netflix OSS.


### Prerequisites:
- Spring Boot, Spring Cloud
- Java 21
- Netflix OSS (basic)


### Scope of the project:
1. Download sample product data set https://www.kaggle.com/PromptCloudHQ/all-jc-penny-products
2. Create the following Spring Boot applications:

---
#### Catalog application
Holds online store product data in-memory from the product data set above. <br>
The application exposes REST API for retrieving products by `uniq_id` and list of products by `sku`.

---
#### Inventory application
Holds online store product availability data. <br>
Generate random availability status for each product from the product data set above and keep it in an in-memory data structure. <br>
The application exposes REST API for retrieving product availability by a list of `uniq_id`.

---
#### Product application
Returns product data to end-clients.
The application exposes REST API for retrieving available products data by `uniq_id` and by `sku` (multiple products are returned). <br>
The REST service makes REST call to catalog application to get product data by `uniq_id` or by `sku`, <br>
and make a call to the inventory application to get product availability and filter out only available product before returning.

---
#### Configuration server
Contains all services configurations. <br>
We need to create an application that will have only one dependency - `spring-cloud-config-server`. <br>
We need to annotate our application runner class with `@EnableConfigServer` annotation. <br>
Default port for config server is `8888`. <br>


##### Implementation with file system backend:
For this implementation we need to
- add next configurations:

```yaml
Spring.profiles.active: native
Spring.cloud.config.server.native.search-locations: path_to_folder
```
```text
First property said to the config server that we will store our configurations in the file system <br>
Second said where to find these configuration files.
```
- add configuration files to local folder


Also in folder with configurations we need to follow next rule:
- There is an `application.yml` file that will share with each service
- Configuration for any of the services have to have the same name as property `spring.application.name` <br>
in the bootstrap file of this service.

**Tip about configurations** <br>
If you need to share the same configuration between two or more services you can separate `application.yml` file to profiles <br>
and in bootstrap file of service set which profiles you want to take from config server.

```yml
spring:
  cloud:
    config:
      server:
        native:
          search-locations: classpath:/shared
  profiles:
    active: native
  security:
    user:
      password: password

server:
  port: 8888

```

---
#### Gateway service
All call to service from user pass through it (calls between services don’t use gateway) <br>
There are two implementations of the gateway server, old and new one. <br>
First we take a look at the old one.
For implementation, we need to add `spring-cloud-starter-netflix-zuul` dependency.
Also, we need to provide configuration of routes in file properties like below.

```yaml
zuul:
  ignoredServices: '*'
  host:
    connect-timeout-millis: 20000
    socket-timeout-millis: 20000

  routes:
    product-service:
      url: http://localhost:8083
      path: /product/**
      stripPrefix: true
      sensitiveHeaders:
```
As you can see we have product service that run on 8083 port, <br>
all requests with prefix `/product/` will be redirected to this service also prefix will be deleted this means that when you make a call <br>
http://gateway-service/product/url-to real call to product service will be by url `/url-to`.

Let’s take a look at a new way for in that case we need to add `spring-cloud-starter-gateway` and provide in configuration file properties like below.

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product_service
          uri: http://localhost:8083
          predicates:
            - Path=/product/**
```
As you can see we have a similar format but with some new changes.
Both ways help us to make a gateway service that will work and handle all requests from UI or mobile.

***Load Balancing*** <br>
You can add load balancer for this you need to create a configuration file with annotation `@LoadBalancerClient(name = “”, configuration = *.class)`, <br>
where it's service name and configuration it’s a class configuration that will contain the destination of each instance of this service. <br>
We don’t provide information about configuration class because it isn't a good idea to implement load balancing functionality <br>
and we recommend **avoiding** implementing it.


---
#### Registry service
***Registering services***

**Implementation** <br>
We need to create a new application with dependency `spring-cloud-starter-netflix-eureka-server` <br>
and add annotation `@EnableEurekaServer` on application class and properties like below.

```yaml
server:
  port: 8761

eureka:
  client:
    registerWithEureka: false
    fetchRegistry: false
```
Except configuration for registry server, you have to configure your clients for this you need to add `spring-cloud-starter-netflix-eureka-client` dependency <br>
and annotation `@EnableEurekaServer` on application class and properties like below.

```yaml
eureka:
  instance:
    prefer-ip-address: true
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
```
All of these need to be added to all of your services for making them registered in registry service. <br>
In configuration we have property `defaultZone` that is an address to registry service, that’s why all clients know where the main registry server, <br>
in some realization there can be cluster of registry services.

***Don’t implement it!*** <br>
No matter how easy it is, don't implement a registry service by yourself because now we have many implementations of such a service in many tools, <br>
for example in `kubernetes` we have health check and automation restart. <br>
If you really need to implement such a service better to use a consul that has better implementation that you can make by your hands. <br>

***Resilience***
**Implementation** <br>
If you want to add `resilience4j` you need to add dependency `resilience4j-***`, where `***` will be the name of a certain pattern of resilience.
Here we describe only two libraries: `circuit breaker` and `retry`.

***Circuit Breaker*** <br>
Circuit breaker is a pattern that prevents cascade failures;
it has a default method that executes when the number or percentage of failure calls to another service reaches its limit.

For implementing you need `resilience4j-circuitbreaker` dependency and add annotation `@CircuitBreaker(name = “”, fallbackMethod = “”)` <br>
with name of circuit breaker and name of fallback method.

***Retry*** <br>
Retry as understood from name make some attempts after failure call. <br>
For implementing you need `resilience4j-retry` dependency and add annotation `@Retry(name = “”)` with name of retry.

---

3. Use `Openfeign` for calls between services.
`OpenFeign` is used for making sync http requests. <br>
We **recommend** using this way for making inner calls between services and calling other external services.

For implementing `Openfeign` after adding dependency you need to add annotation `@EnableFeignClients` and create interface like below.

```java
@FeignClient(value = "product-service", url = "http://localhost:8080/")
public interface ProductServiceClient {

    @GetMapping("/products")
    List<Products> getProducts();
}
```
As you can see we can use `Openfeign` service like common service in java and all logic with calling external service, creating http request, <br>
parsing results and handling errors made by library not by programmers.


4. Use `resilience4j` for protecting inter-component REST calls from the product application.
The fallback behavior is supposed to result in `503 service unavailable` in case of unavailability of any dependant services.
Use synthetic delays (sleep time) in the inventory and catalog applications to increase response latency.
Play with `failureRateThreshold`, `recordExceptions`, `minimumNumberOfCalls` and other configurations to simulate circuit breaker behavior.

### Project assessment
1. Walk through application testing scenario and make sure they pass correctly (items #3-5).
2. Make code review to ensure implementation quality within the scope of the project.
3. Questions on implementation to make sure that trainee understands how `Gateway`, `Configuration server` and `Registration service` work in the capstone application.
---



### API description - TODO

![()](https://img.shields.io/static/v1?label=&message=POST&color=30c030) ```/v1``` **Create**

```json
{
}
```
#### response **<font color='30c030'>201</font>** Created
```json
{
}
```
#### response **<font color='f93e3e'>400</font>**  Bad Request

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1``` **Get**

#### path variable `userId`
#### response **<font color='30c030'>200</font>**  OK
```json
{
}
```
#### response **<font color='f93e3e'>400</font>**  Bad Request

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1``` **Get**

#### path variable `userId`
#### query parameters `from`, `to`
#### response **<font color='30c030'>200</font>**  OK
```json
{
}
```

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1``` **Get**
#### path variable `userId`
#### query parameter `limit`
#### response **<font color='30c030'>200</font>**  OK
```json
{
}
```
---
### Project run

1. Install and run docker and docker-compose
2. ```docker compose up -d```
3. ```./mvnw clean package```
4. ```java -jar target/*SNAPSHOT.jar```