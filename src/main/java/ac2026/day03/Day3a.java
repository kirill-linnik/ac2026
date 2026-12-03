package ac2026.day03;

import java.io.IOException;

import ac2026.Base;

public class Day3a extends Base {
    @Override
    public void solve() throws IOException {
        char[][] matrix = readCharMatrix("day03/3.txt");

        int result = 0;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if ( matrix[i][j] != '#' ){
                    continue;
                }
                for ( int k = i + 1; k < matrix.length; k++) {
                    if ( matrix[k][j] != '#'  ){
                        continue;
                    }
                    int squareSize = k - i;
                    if ( i + squareSize >= matrix.length || j + squareSize >= matrix[i].length ) {
                        continue;
                    }
                    if ( matrix[i + squareSize][j + squareSize] != '#' ){
                        continue;
                    }
                    if ( matrix[i][j + squareSize] != '#' ){
                        continue;
                    }
                    result++;
                }
            }
        }
        System.out.println(result);
    }

    public static void main(String[] args) throws IOException {
        new Day3a().solve();
    }
}
