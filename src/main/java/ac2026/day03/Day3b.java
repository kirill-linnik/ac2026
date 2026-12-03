package ac2026.day03;

import java.io.IOException;

import ac2026.Base;

public class Day3b extends Base {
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
                    for ( int l = j; l < matrix[i].length; l++ ) {
                        if ( matrix[k][l] != '#'  ){ //right dot
                            continue;
                        }
                        int bottomGap = k - i;
                        int rightGap = l - j;
                        int x1 = k + rightGap;
                        int y1 = l - bottomGap;
                        int x2 = i + rightGap;
                        int y2 = j - bottomGap;
                        if ( x1 >= matrix.length || x2 >= matrix[i].length || y1 < 0 || y2 < 0 ) {
                            continue;
                        }
                        if ( matrix[x1][y1] != '#' || matrix[x2][y2] != '#' ){ // check the other two corners of the rotated square
                            continue;
                        }
                        result++; // valid rotated square found
                        
                    }
                }
            }
        }
        System.out.println(result);
    }

    public static void main(String[] args) throws IOException {
        new Day3b().solve();
    }
}
