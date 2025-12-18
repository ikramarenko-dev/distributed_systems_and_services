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
Contains all services configurations.

---
#### Gateway service
All call to service from user pass through it (calls between services don’t use gateway).

---
#### Registry service
Registering services.

---
3. Use `Openfeign` for calls between services.

4. Use `resilience4j` for protecting inter-component REST calls from the product application.
The fallback behavior is supposed to result in `503 service unavailable` in case of unavailability of any dependant services.
Use synthetic delays (sleep time) in the inventory and catalog applications to increase response latency.
Play with `failureRateThreshold`, `recordExceptions`, `minimumNumberOfCalls` and other configurations to simulate circuit breaker behavior.


---
### API description
#### Catalog service API

![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1/catalog/product/by-uniqid/{uniqId}``` **Get product by id**
#### path variable `uniqId`

```json
{
    "uniqId": "013e320f2f2ec0cf5b3ff5418d688528",
    "sku": "pp5006380337",
    "nameTitle": "Alfred Dunner® Essential Pull On Capri Pant",
    "description": "You'll return to our Alfred Dunner pull-on capris again and again when you want an updated, casual look and all the comfort you love.",
    "listPrice": 41.09,
    "salePrice": 24.16,
    "category": "view all",
    "categoryTree": "jcpenney|women|view all",
    "averageProductRating": "4.7 out of 5",
    "productUrl": "http://www.jcpenney.com/alfred-dunner-essential-pull-on-capri-pant/prod.jump",
    "productImageUrls": "http://s7d9.scene7.com/is/image/JCPenney/DP1228201517142050M.tif",
    "brand": "Alfred Dunner",
    "totalNumberReviews": 12
}
```
#### response **<font color='30c030'>200</font>** OK
#### response **<font color='f93e3e'>404</font>**  Not Found

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1/catalog/product/by-sku/{sku}``` **Get products by sku**

#### path variable `sku`
#### response **<font color='30c030'>200</font>**  OK
```json
[
    {
        "uniqId": "b6c0b6bea69c722939585baeac73c13d",
        "sku": "pp5006380337",
        "nameTitle": "Alfred Dunner® Essential Pull On Capri Pant",
        "description": "You'll return to our Alfred Dunner pull-on capris again and again when you want an updated, casual look and all the comfort you love.",
        "listPrice": 41.09,
        "salePrice": 24.16,
        "category": "alfred dunner",
        "categoryTree": "jcpenney|women|alfred dunner",
        "averageProductRating": "4.7 out of 5",
        "productUrl": "http://www.jcpenney.com/alfred-dunner-essential-pull-on-capri-pant/prod.jump",
        "productImageUrls": "http://s7d9.scene7.com/is/image/JCPenney/DP1228201517142050M.tif",
        "brand": "Alfred Dunner",
        "totalNumberReviews": 12
    },
    {
        "uniqId": "93e5272c51d8cce02597e3ce67b7ad0a",
        "sku": "pp5006380337",
        "nameTitle": "Alfred Dunner® Essential Pull On Capri Pant",
        "description": "You'll return to our Alfred Dunner pull-on capris again and again when you want an updated, casual look and all the comfort you love.",
        "listPrice": 41.09,
        "salePrice": 24.16,
        "category": "alfred dunner",
        "categoryTree": "jcpenney|women|alfred dunner",
        "averageProductRating": "4.7 out of 5",
        "productUrl": "http://www.jcpenney.com/alfred-dunner-essential-pull-on-capri-pant/prod.jump",
        "productImageUrls": "http://s7d9.scene7.com/is/image/JCPenney/DP1228201517142050M.tif",
        "brand": "Alfred Dunner",
        "totalNumberReviews": 12
    }
]
```
#### response **<font color='f93e3e'>404</font>**  Not Found

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1/catalog/products``` **Get all products**

#### response **<font color='30c030'>200</font>**  OK
```json
[
    {
        "uniqId": "b6c0b6bea69c722939585baeac73c13d",
        "sku": "pp5006380337",
        "nameTitle": "Alfred Dunner® Essential Pull On Capri Pant",
        "description": "You'll return to our Alfred Dunner pull-on capris again and again when you want an updated, casual look and all the comfort you love.",
        "listPrice": 41.09,
        "salePrice": 24.16,
        "category": "alfred dunner",
        "categoryTree": "jcpenney|women|alfred dunner",
        "averageProductRating": "4.7 out of 5",
        "productUrl": "http://www.jcpenney.com/alfred-dunner-essential-pull-on-capri-pant/prod.jump",
        "productImageUrls": "http://s7d9.scene7.com/is/image/JCPenney/DP1228201517142050M.tif",
        "brand": "Alfred Dunner",
        "totalNumberReviews": 12
    },
    {
        "uniqId": "93e5272c51d8cce02597e3ce67b7ad0a",
        "sku": "pp5006380337",
        "nameTitle": "Alfred Dunner® Essential Pull On Capri Pant",
        "description": "You'll return to our Alfred Dunner pull-on capris again and again when you want an updated, casual look and all the comfort you love.",
        "listPrice": 41.09,
        "salePrice": 24.16,
        "category": "alfred dunner",
        "categoryTree": "jcpenney|women|alfred dunner",
        "averageProductRating": "4.7 out of 5",
        "productUrl": "http://www.jcpenney.com/alfred-dunner-essential-pull-on-capri-pant/prod.jump",
        "productImageUrls": "http://s7d9.scene7.com/is/image/JCPenney/DP1228201517142050M.tif",
        "brand": "Alfred Dunner",
        "totalNumberReviews": 12
    }
]
```

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff) ```/v1/catalog/products-ids``` **Get all products ids**
#### response **<font color='30c030'>200</font>**  OK
```json
[
    "00585d979a1fe44e085aff2b6e0906a8",
    "00ca8646fba7aae09884fad7d4ab0301",
    "00d2234cf541de842d413d97215dcd37"
]
```

---
#### Inventory service API

![()](https://img.shields.io/static/v1?label=&message=POST&color=30c030)  ```/v1/inventory/availability``` **Check products availability by ids**

```json
{
    "uniqIds": [
        "b6c0b6bea69c722939585baeac73c13d",
        "013e320f2f2ec0cf5b3ff5418d688528",
        "cf73bb2bd93bbd6e1bdf48d399992270"
    ]
}
```
#### response **<font color='30c030'>200</font>** OK
```json
[
    {
        "uniqId": "b6c0b6bea69c722939585baeac73c13d",
        "available": false
    },
    {
        "uniqId": "013e320f2f2ec0cf5b3ff5418d688528",
        "available": true
    },
    {
        "uniqId": "cf73bb2bd93bbd6e1bdf48d399992270",
        "available": false
    }
]
```

---
#### Product service API

![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff)  ```/v1/product/by-uniqid/{uniqid}``` **Get product by id**

#### path variable `uniqId`
#### response **<font color='30c030'>200</font>** OK
```json
{
    "uniqId": "00ca8646fba7aae09884fad7d4ab0301",
    "sku": "pp5005930296",
    "name": null,
    "description": "Mix and match your everyday solids with this herringbone-striped French cuff dress shirt, featuring a soft cotton fabric that stretches for comfort.",
    "price": 0.0,
    "stockCount": 0
}
```
#### response **<font color='f93e3e'>404</font>**  Not Found

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff)  ```/v1/product/by-sku/{sku}``` **Get products by sku**

#### path variable `sku`
#### response **<font color='30c030'>200</font>** OK
```json
[
    {
        "uniqId": "00d2234cf541de842d413d97215dcd37",
        "sku": "pp5007210826",
        "name": null,
        "description": "Show him that he is absolutely, hands down, the best Dad you've ever had.",
        "price": 0.0,
        "stockCount": 0
    }
]
```
#### response **<font color='f93e3e'>404</font>**  Not Found

---
#### Gateway API

![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff)  ```/product/by-uniqid/{uniqid}``` **Get product by id**

#### path variable `uniqId`
#### response **<font color='30c030'>200</font>** OK
```json
{
    "uniqId": "00ca8646fba7aae09884fad7d4ab0301",
    "sku": "pp5005930296",
    "name": null,
    "description": "Mix and match your everyday solids with this herringbone-striped French cuff dress shirt, featuring a soft cotton fabric that stretches for comfort.",
    "price": 0.0,
    "stockCount": 0
}
```
#### response **<font color='f93e3e'>404</font>**  Not Found

---
![()](https://img.shields.io/static/v1?label=&message=GET&color=0c90ff)  ```/product/by-sku/{sku}``` **Get products by sku**

#### path variable `sku`
#### response **<font color='30c030'>200</font>** OK
```json
[
    {
        "uniqId": "00d2234cf541de842d413d97215dcd37",
        "sku": "pp5007210826",
        "name": null,
        "description": "Show him that he is absolutely, hands down, the best Dad you've ever had.",
        "price": 0.0,
        "stockCount": 0
    }
]
```
#### response **<font color='f93e3e'>404</font>**  Not Found



---
### Project run

1. ```./mvnw clean package```
2. ```chmod +x scripts/start-all.sh```
3. ```./scripts/start-all.sh```
4. Access API via gateway on `http://localhost:8080`