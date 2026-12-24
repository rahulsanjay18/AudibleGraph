

public class Main{

	public static void main(String[] args) {
		final double DEFAULT_MULTPLIER = 1;
		final double UPPER_BOUND = Note.DEFAULT_FREQ * Note.DEFAULT_FREQ;
		final int EXPONENT = 3;

		// usage: java Main [coefficients [output.wav [sine|square|triangle|sawtooth]]]
		//   coefficients: "c0,c1,c2,..." lowest degree first, the frequency in Hz at time step t (any degree).
		//   e.g. "440,2,1" is f = 440 + 2t + t^2. Without arguments the old t^3 demo is generated.
		if(args.length >= 1){
			double[] c = NoteGenerator.parseCoefficients(args[0]);
			String out = args.length >= 2 ? args[1] : "graph_samples/custom.wav";
			MusicSheet custom = new MusicSheet();
			if(args.length >= 3){
				custom.setWaveform(Waveform.parse(args[2]));
			}
			for(double hz : NoteGenerator.frequencies(c, 100, 20, 20000)){
				custom.addNote(hz, Note.DEFAULT_DURATION);
			}
			StdFileIO.save(out, custom.getArray());
			System.out.println("wrote " + out);
			return;
		}

		MusicSheet sheet = new MusicSheet();
		double f = 0;
		for(int i = 0; i < 100  && f <= UPPER_BOUND; i++){
			f = NoteGenerator.getPolynomialNote(EXPONENT, i + 1) + Note.DEFAULT_FREQ;
			sheet.addNote(f, Note.DEFAULT_DURATION);
		}

		StdFileIO.save("graph_samples/third.wav", sheet.getArray());

		System.out.println("finished.");
		StdAudio.close();
	}

}
