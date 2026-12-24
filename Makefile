# make check : compile everything and run the sound-card-free tests
check:
	mkdir -p out
	javac -d out *.java
	java -ea -cp out Tests
clean:
	rm -rf out
.PHONY: check clean
