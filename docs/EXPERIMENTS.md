# Live demonstration checklist

Do these only after a successful baseline deployment. Record in your own voice. Do not show account passwords, access keys, session tokens or private credentials. Mask your AWS account ID and IP addresses in screenshots; do not alter timestamps or other evidence.

## Before recording

- Start the already-configured EC2 instance and note its current public IP; if your own public IP changes, update the three My IP-only inbound rules.
- Open GitHub Actions, Jenkins pipeline job, Prometheus Targets/Alerts, and EC2 Instance Connect terminal.
- Confirm CI and Jenkins are green, container running and both Prometheus targets UP.
- In the EC2 terminal run: `date -Is; docker ps --filter name=shopcalc-200; curl -fsS 'http://127.0.0.1:8200/score?x=5'`.
- Have an editor open on `ScoreTest.java`: the positiveInput assert should expect 25, not 26.

## E1 — Broken code blocked twice

1. Start recording. Show baseline build numbers and the running score result (25).
2. In GitHub's file editor open `src/test/java/pk/edu/comsats/csc418/ScoreTest.java`. Change only `assertEquals(25L, calc.score(5));` to `assertEquals(26L, calc.score(5));`. Commit to main with a clear message naming E1.
3. Open the new GitHub Actions run. Show Maven test failure; verify the Docker build step is skipped. Record the actual run number and failing assertion.
4. Let Jenkins Poll SCM detect the new commit (about two minutes). Show that Jenkins' Test stage failed, JUnit published the failure, and subsequent package/deploy stages did not run. Do not click Deploy.
5. In the terminal run `date -Is; docker ps --filter name=shopcalc-200; curl -fsS 'http://127.0.0.1:8200/score?x=5'`. Show that the existing container still answers 25.
6. Restore the expected 25L in the GitHub file, commit the correction, and show the corrected CI run and Jenkins build. At the Manual approval stage click Deploy. Wait for a successful smoke test.
7. Capture screenshots: failing CI, skipped image step, failing Jenkins Test stage + number, unchanged container, and recovered CI/Jenkins build.

Suggested explanation: “A wrong expected value causes the test to fail. Both pipelines gate image/deployment stages on the test result. The old healthy deployment remains untouched.”

## E2 — AppDown alert lifecycle

1. Verify Prometheus Targets shows both targets UP and Alerts shows AppDown inactive.
2. Run on EC2: `date -Is; docker stop shopcalc-200`.
3. Open Prometheus Targets and Alerts. Refresh periodically. With a 20-second scrape/evaluation interval and a 1-minute for-duration, AppDown will first become Pending and subsequently Firing. Allow up to around 100 seconds.
4. Capture the Pending and Firing states, showing the time and alert name.
5. Return to Jenkins and use Build Now. This redeploys the tested main branch. Approve at Manual approval; wait for Smoke test success.
6. Refresh Prometheus Targets/Alerts. Show AppDown inactive and app target UP. Capture recovery and successful Jenkins build number.

Suggested explanation: “A target must remain continuously down for the configured duration before an alert fires. The alert resolves after a successful scrape following redeployment.”

## E3 — Configuration drift repaired

1. Show node_exporter UP in Prometheus Targets. On EC2 run `date -Is; sudo systemctl stop node_exporter; systemctl is-active node_exporter`.
2. Wait for the next scrape and show node_exporter DOWN.
3. From the repository checkout run `date -Is; sudo ansible-playbook -i localhost, -c local monitoring/playbook.yml`.
4. Show the changed service-state task and play recap (normally changed=1 when only that service was stopped).
5. Refresh Prometheus Targets: node_exporter is UP. Rerun the playbook and show changed=0.
6. Capture DOWN, playbook repair recap, UP, and idempotent recap.

Suggested explanation: “The declarative state says the service must be enabled and running. Ansible repairs the drift on one run, and reports no further changes on the next.”

## Report and 4–6 minute recording

Gather unaltered screenshots while doing real experiments. Include timestamps, Actions run IDs/numbers, Jenkins build numbers, and the relevant stage/target/alert names. The assignment explicitly requires E1 and E2 live on video; capture E3 as well if possible, because the experiment table requests screen-recorded evidence and report evidence. Include your real incident journal (error, cause, fix) only for problems actually encountered, not made-up incidents. Write the descriptions in your own words as the instructions require. Keep the successful baseline state at the end.
