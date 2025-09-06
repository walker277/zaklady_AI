import math
import random
import numpy as np
import utils
from utils import Player


class MinimaxPlayer(Player):
    def __init__(self):
        super().__init__()
        self.last_action = None

    def next_move(self, board: np.ndarray):
        """
        TODO: replace the random picking with minimax
        :param board: TicTacToe board as 2D ndarray. It contains +1, -1 and 0 values.
                        +1 - player 1
                        -1 - player 2
                         0 - empty
        :return: row, col - position of the next move in board: board[row][col]
        """
        print(self.MARKER)          # marker of the player is +1 or -1
        print(utils.WIN_STATE_LEN)  # winning sequence length
        print(board.shape)  # board size
        print(board)
        print(board[0][0])  # access value
        print(board[0, 0])  # access value
        print(board[:, 0])  # access column
        print(board[1:, :-1])   # sub-matrix

        game_end, winner = utils.evaluate_board_state(board)
        if game_end:
            if winner is None:
                print("DRAW")
            if winner == self.MARKER:
                print("I won")
            if winner == 1:
                print("+1 won")
            if winner == -1:
                print("-1 won")
        print("still playing")



        #zkopirujeme hraci desku
        board2 = np.copy(board)
        #zpustime mimimax pro vyber optimalniho tahu
        _, best_action = self.minimax(board2, utils.WIN_STATE_LEN)
        self.last_action = None
        #vratime akce
        return best_action[0], best_action[1]

       # while True:
          #  row = random.choice(list(range(board.shape[0])))
           # col = random.choice(list(range(board.shape[1])))
            #if board[row][col] == 0:    # if random position is not taken
             #   return row, col
    """
    Metoda spusti algoritmus minimax s cilem Maximializovat tahy maximalniho hrace a minimalizovat tahy minimalniho hrace matplotlib - vizualizace 2d bodu
    """
    def minimax(self, board: np.ndarray,  winning_length: int, alpha=-math.inf, beta=math.inf):
        #do promene koncovy_stav si ulozime nastal koncovy stav, pokud ano tak vratime marker viteze
        koncovy_stav, stav = self.terminal(board, winning_length)
        if koncovy_stav:
            return stav, None
        #otestujeme jestli hraje max hrac
        if self.player(board) == "MAX":
            #cheme vybirat maximum takze nastavime value_max na minus nekonecko
            value_max = -math.inf
            #nejlepsi akci zatim nastavime na none
            best_action = None
            #jdeme pres vsechny moze tahy
            for action in self.actions(board):
                #do value nastavime marker viteze nebo marker remizy
                value,_ = self.minimax(self.result(board, action), winning_length, alpha, beta)
                #prenastavime value_max a best action pokud pokud je value vetsi "chceme maximalizovat"
                if value_max < value:
                    value_max = value
                    best_action = action
                #prenastavime alphu pokud je value_max vetsi pro prorezavani
                alpha = max(alpha, value_max)
                #pokud je alpha vetsi nebo rovno beta tak prorizneme
                if alpha >= beta:
                    break
            #vratime value a best_action
            return value_max, best_action
        #velmi podobne akorat uzpusobeno pro min hrace
        if self.player(board) == "MIN":
            #nastavime na plus nekonecno "cheme minimalizovat"
            value_min = math.inf
            best_action = None
            for action in self.actions(board):
                value,_ = self.minimax(self.result(board, action), winning_length, alpha, beta)
                #pokud je value mensi prenastavime
                if value_min > value:
                    value_min = value
                    best_action = action
                #nastavime betu pro prorezavani
                beta = min(beta, value_min)
                #pokud je beta mensi nebo rovna alpah tak prorizneme
                if beta <= alpha:
                    break
            #vratime value a best action
            return value_min, best_action
    """
    :param board stav hraci desky
    Metoda vybere vsechny mozne akce tj. tahy ktere muze hrac provest
    :return dojrozmerne pole kde pod kazdy indexem se nachazi souradnice tahu, kdy prvni je radek a potom sloupec
    """
    def actions(self, board: np.ndarray):
        len_row = len(board)
        len_col = len(board[0])
        #nastavime velikost pole
        len_actions = len_row * len_col
        #pole naplnime nulami
        actions = np.full((len_actions, 2), 0, dtype=int)
        #nastavime pomocnou promenou na nula
        k = 0
        #postupne jdeme pres vsechny hraci pole
        for i in range(len_row):
            for j in range(len_col):
                #pokud je hraci pole volne, tak muzeme tahnou a ulozime jeho souradnice do pole
                if board[i, j] == 0:
                    actions[k,0] = int(i)
                    actions[k,1] = int(j)
                    k = k +1
        #vyradime z pole prvky s nulama
        actions = actions[:k]
        #vratime
        return actions
    """
    Metoda otestuje jestli nastal koncovy stav, tim ze zkontroluje jestli posledni uskutecneny tah nezpusobil koncovy stav.
    Vzdy prozkouma jestli nenastala winning length ve smerech radka, sloupec, diagonaly
    :param board stav hry
    :param winning length
    """
    def terminal(self, board: np.ndarray, winning_length):
        #otestuje vyherni delku v radce, sloupci a diagonale
        #tah dopravdy udelal protivnik tim padem neni treba testovat protze uz se testovalo ve tride utils v evaluate board state
        if self.last_action is None:
            return False, None
        else:
            row, col = self.last_action
        k = 0
        player = board[row][col]

        #kontrola v radku
        i, j = row, col
        marker = board[i][j]
        #nejdrive se podivame do prava
        while marker == player and i < board.shape[0] and k < winning_length:
            k = k + 1
            i = i + 1
            if i < board.shape[0]:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #jestlize k jeste neni rovno winning length tak se podivame do leva
        i = row-1
        if i >= 0:
            marker = board[i][j]
        while marker == player and i >= 0 and k < winning_length:
            i = i -1
            k = k +1
            if i >= 0:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #kontrola ve sloupci
        k = 0
        i, j = row, col
        marker = board[i][j]
        #nejdrive se podivame dolu
        while marker == player and j < board.shape[1] and k < winning_length:
            k = k + 1
            j = j + 1
            if j < board.shape[1]:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #jestlize k jeste neni rovno winning length tak se podivame nahoru
        j = col-1
        if j >= 0:
            marker = board[i][j]
        while marker == player and j >= 0 and k < winning_length:
            k = k +1
            j = j -1
            if j >= 0:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #kontroluj diagonaly
        k = 0
        i, j = row, col
        marker = board [i][j]
        #nejdrive se podivame doprava nahoru
        while marker == player and j >= 0 and i < board.shape[0] and k < winning_length:
            k = k + 1
            j = j - 1
            i = i + 1
            if j >= 0 and i < board.shape[0]:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #pak doleva dolu
        i, j = row-1, col+1
        if j < board.shape[1] and i >= 0:
            marker = board[i][j]
        while marker == player and j < board.shape[1] and i >= 0 and k < winning_length:
            k = k +1
            j = j +1
            i = i -1
            if j < board.shape[1] and i >= 0:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #do leva nahoru
        k = 0
        i, j = row, col
        marker = board[i][j]
        while marker == player and j >= 0 and i >= 0 and k < winning_length:
            k = k + 1
            j = j - 1
            i = i - 1
            if j >= 0 and i >=0:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #doprava dolu
        i, j = row+1, col+1
        if j < board.shape[1] and i < board.shape[0]:
            marker = board [i][j]
        while marker == player and j < board.shape[1] and i < board.shape[0] and k < winning_length:
            k = k +1
            j = j +1
            i = i +1
            if j < board.shape[1] and i < board.shape[0]:
                marker = board[i][j]
        if k == winning_length:
            return True, marker
        #test remizy
        if np.any(board == 0):
            return False, None
        return True, 0
    """
    :param board: stav hry reprezentovany dovjrozmernym polem
    Metoda zjisti ktery hrac je na tahu, tim ze spocita pocet poli zaplnenych hracem 1, pak pro hrace -1.
    Pokud ma min player vice nebo stejne zetonu tak hraje Max player (znaci hrace 1), jinak min (znaci ze ma tahnout player -1) 
    """
    def player(self, board: np.ndarray):
        player_min = 0
        player_max = 0
        #jdeme postupne pres vsechny prvky a napocitame pocet zetonu hracu
        for row in board:
            for col in row:
                if col == -1:
                    player_min = player_min + 1
                elif col == 1:
                    player_max = player_max + 1
        #pokud ma min player vice nebo stejne zetonu tak hraje max player, jinak min
        if player_min >= player_max:
            return "MAX"
        else:
            return "MIN"
    """
    Metoda vrati pole s provedenym zkusebnim tahem
    """
    def result(self, board: np.ndarray, action: np.array):
        #nakopirujeme pole
        board2 = np.copy(board)
        #nastavime posledni akci na provadenou action
        self.last_action = action
        #zjistime ktery hrac hraje a dle toho nastavime zeton
        if self.player(board) == "MAX":
            marker = 1
        else:
            marker = -1
        #provedem tah
        board2[action[0], action[1]] = marker
        return board2

