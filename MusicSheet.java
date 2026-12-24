import java.util.ArrayList;

class MusicSheet{
  private ArrayList<Note> sheet;
  private Waveform waveform = Waveform.SINE;

  MusicSheet(){
      sheet = new ArrayList<>();
  }

  MusicSheet(double[] freq, double[] durations){
	  this();

    if(freq.length != durations.length){
		  throw new IllegalArgumentException("IllegalArgumentException: freq array and durations array are not the same length");
	  }

	  for(int i = 0; i < freq.length; i++){
		  sheet.add(new Note(freq[i], durations[i]));
	  }

  }

  /** Tone shape used by getArray()/play(); default SINE (ticket #4). */
  void setWaveform(Waveform w){
      this.waveform = w;
  }

  void addNote(double freq, double duration){
      addNote(new Note(freq, duration));
  }

  void addNote(Note n){
      sheet.add(n);
  }

  void play() {
	  // play the continuous signal (not note by note: restarting the phase of each note is what made the pops)
	  for (double a : getArray()) {
		  StdAudio.play(a);
	  }
  }

  /**
   * The whole sheet as samples. The sine's phase carries over from one note to the next, so the
   * waveform has no jump at note boundaries (ticket #3: the "popping" came from every note
   * restarting at phase 0 in the middle of the previous cycle). Each note has exactly
   * round(SAMPLE_RATE * duration) samples.
   */
  double[] getArray(){
      ArrayList<Double> tones = new ArrayList<>();
      double phase = 0;

      for(Note n : sheet){
          int samples = (int) Math.round(StdAudio.SAMPLE_RATE * n.getDuration());
          double step = 2 * Math.PI * n.getFrequency() / StdAudio.SAMPLE_RATE;
          for(int i = 0; i < samples; i++){
              tones.add(waveform.sample(phase));
              phase += step;
          }
          phase %= 2 * Math.PI;
      }

      return tones.stream().mapToDouble(d -> d).toArray();
  }

}
