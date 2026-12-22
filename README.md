# CSC418 final lab — ShopCalc

A Java 17 application, test-gated CI pipeline, Jenkins deployment pipeline, and localhost Ansible monitoring for N = 200.

## Personal parameters

| Parameter | Value |
|---|---|
| Registration number | FA23-BSE-200 |
| Host application port | 8200 |
| Formula | score(x) = 4x + 5 |
| HighCPU threshold | 60% |
| Prometheus scrape/evaluation interval | 20s |
| Docker image and container name | shopcalc-200 |

## Run locally

```bash
mvn -B test
mvn -B package
docker build -t shopcalc-200:local .
docker run -d --name shopcalc-200 -e REG_NO=FA23-BSE-200 -p 8200:8080 shopcalc-200:local
curl -i http://localhost:8200/score?x=5
curl -i http://localhost:8200/score?x=-3
curl -i http://localhost:8200/score
curl -i http://localhost:8200/metrics
```

Expected scores: x=5 -> 25, x=-3 -> -7. Missing/non-integer x -> HTTP 400.

## Pipeline

GitHub Actions uses Maven testing before building both amd64 and arm64 Docker images. A Jenkins declarative Pipeline job (Pipeline script from SCM, Git branch main, Script Path Jenkinsfile) polls the same repository. It compiles, runs and publishes JUnit results, packages/archives the JAR, builds a numbered Docker image, pauses for manual approval, then deploys and smoke-tests two scores. No repository secret is required for the public Git URL.

## Monitoring

From the EC2 checkout (Amazon Linux 2023, x86_64, Ansible installed):

```bash
sudo ansible-playbook -i localhost, -c local monitoring/playbook.yml
sudo ansible-playbook -i localhost, -c local monitoring/playbook.yml
```

The second run should report changed=0 when the host is already converged. Prometheus scrapes the application and node_exporter every 20 seconds. Its AppDown condition is an unsuccessful app scrape for one minute, and HighCPU uses average non-idle CPU above 60% for one minute.

## Network boundaries

Allow TCP 8200, 8080 and 9090 only from the student's current public IP as a single /32. Allow SSH only from the regional AWS-managed EC2 Instance Connect IPv4 prefix list. Keep port 9100 closed externally; node_exporter binds to loopback.
