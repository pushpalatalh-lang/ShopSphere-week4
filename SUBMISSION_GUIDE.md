# Submission guide (Week 4)

## Checklist mapped to "Done When"
- [ ] Invalid product/order request returns clean 400 JSON: open the dashboard, press **Invalid product** in the Error lab
- [ ] Missing product/order returns clean 404 JSON: press **Missing product**
- [ ] Swagger UI at `/swagger-ui.html` lists every endpoint and you can "Try it out"
- [ ] `mvn test` runs 13 tests and all pass: **screenshot this**
- [ ] A new developer can run it using only the README

## Push to GitHub
```bash
git init
git add .
git commit -m "Week 4: validation, global error handler, tests, Swagger docs, dashboard"
git branch -M main
git remote add origin https://github.com/<your-username>/shopsphere.git
git push -u origin main
```
(If you are continuing your Week 3 repo, copy these files into it instead and commit there.)

## 45-second demo script
1. (0-10s) Dashboard at `localhost:8080`: show stats and product cards.
2. (10-20s) Press **Order now**, place an order. Point out stock going down.
3. (20-32s) Error lab: press **Invalid product** (400) then **Missing product** (404). Show the clean JSON.
4. (32-45s) Open Swagger UI, expand an endpoint, press Try it out, Execute.

## LinkedIn post template
> 🚀 Week 4 of my Java Spring Boot internship: I hardened ShopSphere, my e-commerce API.
>
> ✅ Request validation with @Valid + Bean Validation
> ✅ Global exception handling with @ControllerAdvice (clean 400/404 JSON, no stack traces)
> ✅ 13 JUnit + Mockito tests, all green
> ✅ Interactive API docs with Swagger UI (springdoc-openapi)
> ✅ Bonus: order cancellation that restores stock in one @Transactional method
>
> Biggest lesson: good error messages are part of the product.
>
> Code: <your GitHub link>
> #Java #SpringBoot #BackendDevelopment #Internship #Swagger #JUnit
